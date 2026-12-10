package org.entidades;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.dtos.AnimatronicoDTO;
import org.dtos.AtaqueDTO;
import org.dtos.EfectoAnimatronicoDTO;
import org.dtos.EquiposDTO;
import org.dtos.EstadoLobbyDTO;
import org.dtos.GrupoFabricaDTO;
import org.dtos.GrupoJugadorLobbyDTO;
import org.dtos.HabilidadDTO;
import org.dtos.JugadorDTO;
import org.dtos.JugadorLobbyDTO;
import org.dtos.LobbyDTO;
import org.dtos.ParticipanteDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.dtos.SolicitudAnimatronicoFabricaDTO;
import org.enums.Equipo;
import org.enums.TipoAnimatronico;

public class Lobby {
    public static final int MINIMO_JUGADORES = 2;
    public static final int MAXIMO_JUGADORES = 4;

    private final Map<String, JugadorLobbyDTO> jugadores;
    private final Map<String, JugadorLobbyDTO> solicitudesPendientes;
    private final Fabrica fabrica;
    private String urlCampo;
    private String urlMusica;
    private String idAnfitrion;
    private boolean partidaCreada;
    private boolean inicializada;
    private BatallaCampo batallaCampo;

    public Lobby() {
        this(new LobbyDTO(new ArrayList<>(), null, null));
    }

    public Lobby(LobbyDTO lobbyDTO) {
        if (lobbyDTO == null) {
            throw new IllegalArgumentException("La configuracion del lobby no puede ser nula.");
        }
        this.jugadores = new LinkedHashMap<>();
        this.solicitudesPendientes = new LinkedHashMap<>();
        this.urlCampo = lobbyDTO.getUrlCampo();
        this.urlMusica = lobbyDTO.getUrlMusica();
        this.inicializada = false;
        this.partidaCreada = false;
        this.fabrica = new Fabrica();
        this.batallaCampo = null;

        if (lobbyDTO.getJugadores() != null) {
            for (JugadorLobbyDTO jugador : lobbyDTO.getJugadores()) {
                agregarJugador(jugador);
            }
        }
        if (!jugadores.isEmpty()) {
            idAnfitrion = jugadores.keySet().iterator().next();
            partidaCreada = true;
        }
    }

    public Lobby(EquiposDTO equiposDTO) {
        this(convertirEquiposALobby(equiposDTO));
    }

    public synchronized String crearPartida(
            String nombre,
            byte[] avatar,
            String rutaCancion,
            String rutaCampo) {
        if (partidaCreada) {
            throw new IllegalStateException("Ya existe una partida en el servidor.");
        }
        validarDatosJugador(nombre, avatar);
        if (rutaCancion == null || rutaCancion.isBlank()
                || rutaCampo == null || rutaCampo.isBlank()) {
            throw new IllegalArgumentException("La ruta de la cancion y del campo son obligatorias.");
        }

        String id = UUID.randomUUID().toString();
        idAnfitrion = id;
        urlMusica = rutaCancion;
        urlCampo = rutaCampo;
        partidaCreada = true;
        agregarJugador(new JugadorLobbyDTO(
                id,
                nombre.trim(),
                avatar.clone(),
                Equipo.Team1,
                new AnimatronicoDTO[0],
                false
        ));
        return id;
    }

    public synchronized String solicitarUnion(String nombre, byte[] avatar) {
        validarConfiguracionAbierta();
        validarDatosJugador(nombre, avatar);
        if (jugadores.size() + solicitudesPendientes.size() >= MAXIMO_JUGADORES) {
            throw new IllegalStateException("La partida esta llena o no tiene lugares disponibles.");
        }

        String idSolicitud = UUID.randomUUID().toString();
        solicitudesPendientes.put(idSolicitud, new JugadorLobbyDTO(
                idSolicitud,
                nombre.trim(),
                avatar.clone(),
                null,
                new AnimatronicoDTO[0],
                false
        ));
        return idSolicitud;
    }

    public synchronized void resolverSolicitudUnion(
            String solicitanteIdAnfitrion,
            String idSolicitud,
            boolean aceptar) {
        validarAnfitrion(solicitanteIdAnfitrion);
        validarConfiguracionAbierta();
        JugadorLobbyDTO solicitante = solicitudesPendientes.get(idSolicitud);
        if (solicitante == null) {
            throw new IllegalArgumentException("No existe la solicitud de union.");
        }
        if (aceptar) {
            if (jugadores.size() >= MAXIMO_JUGADORES) {
                throw new IllegalStateException("La partida esta llena.");
            }
            Equipo equipo = equipoPorDefecto();
            JugadorLobbyDTO jugadorAceptado = new JugadorLobbyDTO(
                    solicitante.getId(),
                    solicitante.getNombre(),
                    solicitante.getAvatar(),
                    equipo,
                    new AnimatronicoDTO[0],
                    false
            );
            validarMaximosPorEquipo(null, equipo, jugadorAceptado);
            agregarJugador(jugadorAceptado);
            desmarcarTodosComoListos();
        }
        solicitudesPendientes.remove(idSolicitud);
    }

    public synchronized void seleccionarEquipo(String idJugador, Equipo equipo) {
        validarConfiguracionAbierta();
        JugadorLobbyDTO jugador = obtenerJugador(idJugador);
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo seleccionado es obligatorio.");
        }
        if (jugadores.size() < 2) {
            throw new IllegalStateException("Se necesita otro jugador para asignar los equipos.");
        }
        if (jugadores.size() == 2 && jugador.getEquipo() != equipo) {
            throw new IllegalStateException("Con dos jugadores los equipos son fijos, uno por equipo.");
        }
        if (jugador.getEquipo() != equipo) {
            validarDistribucionEquipos(idJugador, equipo);
            validarMaximosPorEquipo(idJugador, equipo, null);
            jugadores.put(idJugador, new JugadorLobbyDTO(
                    jugador.getId(),
                    jugador.getNombre(),
                    jugador.getAvatar(),
                    equipo,
                    jugador.getGrupo(),
                    false
            ));
            desmarcarTodosComoListos();
        }
    }

    public synchronized void seleccionarGrupo(String idJugador, GrupoFabricaDTO solicitudGrupo) {
        validarConfiguracionAbierta();
        JugadorLobbyDTO jugador = obtenerJugador(idJugador);
        if (jugador.getEquipo() == null) {
            throw new IllegalStateException("El jugador debe tener equipo antes de elegir animatronicos.");
        }
        if (solicitudGrupo == null || solicitudGrupo.getAnimatronicos() == null
                || solicitudGrupo.getAnimatronicos().isEmpty()) {
            throw new IllegalArgumentException("El grupo debe incluir al menos un animatronico.");
        }
        int maximo = maximoAnimatronicos(jugador.getEquipo());
        if (solicitudGrupo.getAnimatronicos().size() > maximo) {
            throw new IllegalArgumentException("El jugador no puede elegir mas de " + maximo + " animatronicos.");
        }

        Set<TipoAnimatronico> tiposElegidos = obtenerTiposEnUso(idJugador);
        List<SolicitudAnimatronicoFabricaDTO> solicitudesServidor = new ArrayList<>();
        for (SolicitudAnimatronicoFabricaDTO solicitud : solicitudGrupo.getAnimatronicos()) {
            if (solicitud == null || solicitud.getTipo() == null) {
                throw new IllegalArgumentException("Cada animatronico seleccionado debe tener un tipo.");
            }
            if (!tiposElegidos.add(solicitud.getTipo())) {
                throw new IllegalArgumentException("No se puede repetir un animatronico en la partida.");
            }
            solicitudesServidor.add(new SolicitudAnimatronicoFabricaDTO(
                    idJugador + "-" + solicitud.getTipo().name(),
                    solicitud.getTipo(),
                    solicitudesServidor.isEmpty()
            ));
        }

        AnimatronicoDTO[] grupo = crearGrupo(new GrupoFabricaDTO(solicitudesServidor));
        jugadores.put(idJugador, new JugadorLobbyDTO(
                jugador.getId(),
                jugador.getNombre(),
                jugador.getAvatar(),
                jugador.getEquipo(),
                grupo,
                false
        ));
    }

    public synchronized void marcarListo(String idJugador, boolean listo) {
        validarConfiguracionAbierta();
        JugadorLobbyDTO jugador = obtenerJugador(idJugador);
        if (listo) {
            validarGrupoJugador(jugador);
        }
        jugadores.put(idJugador, new JugadorLobbyDTO(
                jugador.getId(),
                jugador.getNombre(),
                jugador.getAvatar(),
                jugador.getEquipo(),
                jugador.getGrupo(),
                listo
        ));
    }

    private void agregarJugador(JugadorLobbyDTO jugador) {
        validarLobbyAbierto();
        if (jugador == null || jugador.getId() == null || jugador.getId().isBlank()) {
            throw new IllegalArgumentException("El jugador del lobby debe tener id.");
        }
        if (jugadores.containsKey(jugador.getId())) {
            throw new IllegalArgumentException("El jugador ya esta unido al lobby.");
        }
        if (jugadores.size() >= MAXIMO_JUGADORES) {
            throw new IllegalStateException("El lobby no permite mas de " + MAXIMO_JUGADORES + " jugadores.");
        }
        jugadores.put(jugador.getId(), jugador);
    }

    public synchronized void registrarGrupo(GrupoJugadorLobbyDTO grupo) {
        if (grupo == null || grupo.getGrupo() == null) {
            throw new IllegalArgumentException("El grupo del jugador no puede ser nulo.");
        }
        List<SolicitudAnimatronicoFabricaDTO> solicitudes = new ArrayList<>();
        for (AnimatronicoDTO animatronico : grupo.getGrupo()) {
            if (animatronico == null || animatronico.getTipo() == null) {
                throw new IllegalArgumentException("El grupo contiene un animatronico invalido.");
            }
            solicitudes.add(new SolicitudAnimatronicoFabricaDTO(animatronico.getTipo()));
        }
        seleccionarGrupo(grupo.getIdJugador(), new GrupoFabricaDTO(solicitudes));
        if (grupo.isListo()) {
            marcarListo(grupo.getIdJugador(), true);
        }
    }

    public synchronized ResultadoAtaqueDTO iniciarPartida(String solicitanteIdAnfitrion) {
        validarAnfitrion(solicitanteIdAnfitrion);
        validarPuedeIniciar();
        inicializada = true;
        batallaCampo = new BatallaCampo(crearJugadoresParaBatalla(), urlCampo, urlMusica);
        return construirResultado();
    }

    public synchronized ResultadoAtaqueDTO atacar(AtaqueDTO ataque) {
        if (batallaCampo == null) {
            throw new IllegalStateException("La partida debe iniciarse antes de atacar.");
        }
        if (ataque != null) {
            batallaCampo.atacar(
                    ataque.getIdJugador(),
                    ataque.getIdAnimatronico(),
                    ataque.getTipoHabilidad()
            );
        }
        return construirResultado();
    }

    public AnimatronicoDTO crearAnimatronico(SolicitudAnimatronicoFabricaDTO solicitud) {
        if (solicitud == null || solicitud.getTipo() == null) {
            throw new IllegalArgumentException("La solicitud de animatronico no puede estar vacia.");
        }
        String id = solicitud.getIdAnimatronico() != null
                ? solicitud.getIdAnimatronico()
                : solicitud.getTipo().name();
        return convertirAnimatronicoADTO(
                fabrica.crearAnimatronico(id, solicitud.getTipo(), solicitud.isTurnoAnimatronico())
        );
    }

    public AnimatronicoDTO[] crearGrupo(GrupoFabricaDTO solicitudGrupo) {
        if (solicitudGrupo == null || solicitudGrupo.getAnimatronicos() == null) {
            return new AnimatronicoDTO[0];
        }
        List<AnimatronicoDTO> grupo = new ArrayList<>();
        for (SolicitudAnimatronicoFabricaDTO solicitud : solicitudGrupo.getAnimatronicos()) {
            grupo.add(crearAnimatronico(solicitud));
        }
        return grupo.toArray(new AnimatronicoDTO[0]);
    }

    public synchronized EstadoLobbyDTO obtenerEstado() {
        return new EstadoLobbyDTO(
                convertirJugadoresADTO(),
                inicializada,
                puedeIniciar(),
                MINIMO_JUGADORES,
                MAXIMO_JUGADORES
        );
    }

    public synchronized LobbyDTO obtenerLobby() {
        return new LobbyDTO(new ArrayList<>(jugadores.values()), urlCampo, urlMusica);
    }

    public synchronized ResultadoAtaqueDTO obtenerResultadoPartida() {
        return batallaCampo != null ? construirResultado() : null;
    }

    public synchronized List<JugadorLobbyDTO> obtenerSolicitudesPendientes(String idJugador) {
        if (idAnfitrion == null || !idAnfitrion.equals(idJugador)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(solicitudesPendientes.values());
    }

    public synchronized boolean hayPartida() {
        return partidaCreada;
    }

    public synchronized String obtenerIdAnfitrion() {
        return idAnfitrion;
    }

    private ResultadoAtaqueDTO construirResultado() {
        ParticipanteDTO atacante = null;
        Jugador jugadorAtacante = batallaCampo.getUltimoJugadorAtacante();
        Animatronico animatronicoAtacante = batallaCampo.getUltimoAnimatronicoAtacante();
        if (jugadorAtacante != null && animatronicoAtacante != null) {
            atacante = new ParticipanteDTO(
                    convertirJugadorADTO(jugadorAtacante),
                    convertirAnimatronicoADTO(animatronicoAtacante)
            );
        }

        List<ParticipanteDTO> afectados = new ArrayList<>();
        for (Animatronico afectado : batallaCampo.getUltimosAfectados()) {
            Jugador duenio = encontrarJugadorDeAnimatronico(afectado);
            if (duenio != null) {
                afectados.add(new ParticipanteDTO(
                        convertirJugadorADTO(duenio),
                        convertirAnimatronicoADTO(afectado)
                ));
            }
        }

        List<JugadorDTO> jugadoresDTO = new ArrayList<>();
        for (Jugador jugador : batallaCampo.getJugadores()) {
            jugadoresDTO.add(convertirJugadorADTO(jugador));
        }

        List<EfectoAnimatronicoDTO> efectos = new ArrayList<>();
        for (Jugador jugador : batallaCampo.getJugadores()) {
            if (jugador.getGrupo() == null) {
                continue;
            }
            for (Animatronico animatronico : jugador.getGrupo()) {
                if (animatronico != null) {
                    for (EfectoAnimatronico efecto : animatronico.obtenerEfectos(jugador.getId())) {
                        efectos.add(new EfectoAnimatronicoDTO(
                                efecto.getIdJugador(),
                                efecto.getIdAnimatronico(),
                                efecto.getTipoAnimatronico(),
                                efecto.getNombre(),
                                efecto.getValor(),
                                efecto.getTurnosRestantes(),
                                efecto.isPositivo()
                        ));
                    }
                }
            }
        }

        Equipo equipoGanador = batallaCampo.getGanador() != null
                ? batallaCampo.getGanador().getEquipo()
                : null;
        String idJugadorTurno = batallaCampo.getJugadorActual() != null
                ? batallaCampo.getJugadorActual().getId()
                : null;
        return new ResultadoAtaqueDTO(
                atacante,
                afectados,
                jugadoresDTO,
                efectos,
                idJugadorTurno,
                equipoGanador,
                null
        );
    }

    private JugadorDTO convertirJugadorADTO(Jugador jugador) {
        Animatronico[] grupo = jugador.getGrupo();
        AnimatronicoDTO[] grupoDTO = new AnimatronicoDTO[grupo != null ? grupo.length : 0];
        if (grupo != null) {
            for (int i = 0; i < grupo.length; i++) {
                if (grupo[i] != null) {
                    grupoDTO[i] = convertirAnimatronicoADTO(grupo[i]);
                }
            }
        }
        return new JugadorDTO(
                jugador.getId(),
                jugador.getNombre(),
                jugador.getAvatar(),
                grupoDTO,
                jugador.miTurno(),
                jugador.getEquipo()
        );
    }

    private AnimatronicoDTO convertirAnimatronicoADTO(Animatronico animatronico) {
        Habilidad[] habilidades = animatronico.getHabilidades();
        HabilidadDTO[] habilidadesDTO = new HabilidadDTO[habilidades != null ? habilidades.length : 0];
        if (habilidades != null) {
            for (int i = 0; i < habilidades.length; i++) {
                if (habilidades[i] != null) {
                    habilidadesDTO[i] = new HabilidadDTO(
                            habilidades[i].getPoder(),
                            habilidades[i].getTipo(),
                            habilidades[i].getDescripcion()
                    );
                }
            }
        }
        return new AnimatronicoDTO(
                animatronico.getIdAnimatronico(),
                animatronico.getTipo(),
                animatronico.isTurnoAnimatronico(),
                animatronico.getFuerza(),
                animatronico.getArmadura(),
                animatronico.getVidaActual(),
                animatronico.getVidaTotal(),
                habilidadesDTO,
                animatronico.sigueVivo()
        );
    }

    private Jugador encontrarJugadorDeAnimatronico(Animatronico animatronico) {
        for (Jugador jugador : batallaCampo.getJugadores()) {
            if (jugador.getGrupo() == null) {
                continue;
            }
            for (Animatronico integrante : jugador.getGrupo()) {
                if (integrante == animatronico) {
                    return jugador;
                }
            }
        }
        return null;
    }

    private List<Jugador> crearJugadoresParaBatalla() {
        List<Jugador> jugadoresBatalla = new ArrayList<>();
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            jugadoresBatalla.add(new Jugador(
                    jugador.getId(),
                    jugador.getNombre(),
                    jugador.getAvatar(),
                    mapearGrupoDTOaEntidades(jugador.getGrupo()),
                    jugador.getEquipo()
            ));
        }
        return jugadoresBatalla;
    }

    private static LobbyDTO convertirEquiposALobby(EquiposDTO equiposDTO) {
        if (equiposDTO == null || equiposDTO.getJugadores() == null) {
            throw new IllegalArgumentException("La configuracion de equipos no puede ser nula.");
        }

        List<JugadorLobbyDTO> jugadoresLobby = new ArrayList<>();
        for (JugadorDTO jugador : equiposDTO.getJugadores()) {
            if (jugador != null) {
                jugadoresLobby.add(new JugadorLobbyDTO(
                        jugador.getId(),
                        jugador.getNombre(),
                        jugador.getAvatar(),
                        jugador.getEquipo(),
                        jugador.getGrupo(),
                        true
                ));
            }
        }
        return new LobbyDTO(jugadoresLobby, equiposDTO.getUrlCampo(), equiposDTO.getUrlMusica());
    }

    private void validarLobbyAbierto() {
        if (inicializada) {
            throw new IllegalStateException("No se pueden unir jugadores cuando la partida ya inicio.");
        }
    }

    private void validarConfiguracionAbierta() {
        if (!partidaCreada) {
            throw new IllegalStateException("No existe una partida creada.");
        }
        validarLobbyAbierto();
    }

    private void validarAnfitrion(String solicitanteId) {
        if (idAnfitrion == null || !idAnfitrion.equals(solicitanteId)) {
            throw new IllegalArgumentException("Solo el anfitrion puede realizar esta accion.");
        }
    }

    private void validarDatosJugador(String nombre, byte[] avatar) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio.");
        }
        if (avatar == null || avatar.length == 0) {
            throw new IllegalArgumentException("El avatar del jugador debe enviarse como bytes.");
        }
    }

    private JugadorLobbyDTO obtenerJugador(String idJugador) {
        if (idJugador == null || !jugadores.containsKey(idJugador)) {
            throw new IllegalArgumentException("El jugador no pertenece a la partida.");
        }
        return jugadores.get(idJugador);
    }

    private Equipo equipoPorDefecto() {
        int team1 = contarJugadores(Equipo.Team1, null, null);
        int team2 = contarJugadores(Equipo.Team2, null, null);
        return team1 <= team2 ? Equipo.Team1 : Equipo.Team2;
    }

    private int maximoAnimatronicos(Equipo equipo) {
        return contarJugadores(equipo, null, null) == 1 ? 8 : 4;
    }

    private Set<TipoAnimatronico> obtenerTiposEnUso(String idJugadorExcluir) {
        Set<TipoAnimatronico> tipos = new HashSet<>();
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            if (jugador.getId().equals(idJugadorExcluir) || jugador.getGrupo() == null) {
                continue;
            }
            for (AnimatronicoDTO animatronico : jugador.getGrupo()) {
                if (animatronico != null && animatronico.getTipo() != null) {
                    tipos.add(animatronico.getTipo());
                }
            }
        }
        return tipos;
    }

    private void validarGrupoJugador(JugadorLobbyDTO jugador) {
        if (jugador.getEquipo() == null || !grupoCompleto(jugador.getGrupo())) {
            throw new IllegalStateException("El jugador debe seleccionar un grupo valido antes de estar listo.");
        }
        int maximo = maximoAnimatronicos(jugador.getEquipo());
        if (jugador.getGrupo().length > maximo) {
            throw new IllegalStateException("El grupo excede el maximo permitido de " + maximo + " animatronicos.");
        }
        Set<TipoAnimatronico> tipos = obtenerTiposEnUso(jugador.getId());
        for (AnimatronicoDTO animatronico : jugador.getGrupo()) {
            if (!tipos.add(animatronico.getTipo())) {
                throw new IllegalStateException("No se puede repetir un animatronico en la partida.");
            }
        }
    }

    private void validarDistribucionEquipos(String idJugadorMover, Equipo equipoDestino) {
        int team1 = contarJugadores(Equipo.Team1, idJugadorMover, equipoDestino);
        int team2 = contarJugadores(Equipo.Team2, idJugadorMover, equipoDestino);
        if (!distribucionValida(jugadores.size(), team1, team2)) {
            throw new IllegalArgumentException("La distribucion de equipos no cumple las reglas de la partida.");
        }
    }

    private int contarJugadores(Equipo equipo, String idJugadorMover, Equipo equipoDestino) {
        int cantidad = 0;
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            Equipo asignado = jugador.getId().equals(idJugadorMover)
                    ? equipoDestino
                    : jugador.getEquipo();
            if (asignado == equipo) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private boolean distribucionValida(int total, int team1, int team2) {
        if (total == 2 || total == 3) {
            return team1 >= 1 && team2 >= 1 && Math.abs(team1 - team2) == total - 2;
        }
        return total == 4 && team1 == 2 && team2 == 2;
    }

    private boolean distribucionActualValida() {
        int team1 = contarJugadores(Equipo.Team1, null, null);
        int team2 = contarJugadores(Equipo.Team2, null, null);
        return distribucionValida(jugadores.size(), team1, team2);
    }

    private void validarMaximosPorEquipo(
            String idJugadorMover,
            Equipo equipoDestino,
            JugadorLobbyDTO jugadorNuevo) {
        int team1 = contarJugadores(Equipo.Team1, idJugadorMover, equipoDestino);
        int team2 = contarJugadores(Equipo.Team2, idJugadorMover, equipoDestino);
        if (jugadorNuevo != null && jugadorNuevo.getEquipo() == Equipo.Team1) {
            team1++;
        } else if (jugadorNuevo != null && jugadorNuevo.getEquipo() == Equipo.Team2) {
            team2++;
        }

        for (JugadorLobbyDTO jugador : jugadores.values()) {
            Equipo equipo = jugador.getId().equals(idJugadorMover)
                    ? equipoDestino
                    : jugador.getEquipo();
            validarMaximoGrupo(jugador, equipo == Equipo.Team1 ? team1 : team2);
        }
        if (jugadorNuevo != null) {
            validarMaximoGrupo(jugadorNuevo, jugadorNuevo.getEquipo() == Equipo.Team1 ? team1 : team2);
        }
    }

    private void validarMaximoGrupo(JugadorLobbyDTO jugador, int integrantesEquipo) {
        int maximo = integrantesEquipo == 1 ? 8 : 4;
        int cantidad = jugador.getGrupo() == null ? 0 : jugador.getGrupo().length;
        if (cantidad > maximo) {
            throw new IllegalStateException(
                    "El cambio de equipo excede el maximo de " + maximo + " animatronicos de " + jugador.getNombre() + "."
            );
        }
    }

    private void desmarcarTodosComoListos() {
        for (JugadorLobbyDTO jugador : new ArrayList<>(jugadores.values())) {
            jugadores.put(jugador.getId(), new JugadorLobbyDTO(
                    jugador.getId(),
                    jugador.getNombre(),
                    jugador.getAvatar(),
                    jugador.getEquipo(),
                    jugador.getGrupo(),
                    false
            ));
        }
    }

    private void validarPuedeIniciar() {
        if (!puedeIniciar()) {
            throw new IllegalStateException(
                    "La partida requiere de 2 a 4 jugadores, equipos validos, grupos unicos y todos listos."
            );
        }
    }

    private boolean puedeIniciar() {
        if (!partidaCreada || inicializada || !solicitudesPendientes.isEmpty()) {
            return false;
        }
        if (jugadores.size() < MINIMO_JUGADORES || jugadores.size() > MAXIMO_JUGADORES
                || !distribucionActualValida() || !todosListos() || !todosConGrupoCompleto()) {
            return false;
        }
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            try {
                validarGrupoJugador(jugador);
            } catch (IllegalArgumentException | IllegalStateException e) {
                return false;
            }
        }
        return true;
    }

    private boolean todosListos() {
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            if (jugador == null || !jugador.isListo()) {
                return false;
            }
        }
        return true;
    }

    private boolean todosConGrupoCompleto() {
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            if (jugador == null || jugador.getEquipo() == null || !grupoCompleto(jugador.getGrupo())) {
                return false;
            }
        }
        return true;
    }

    private boolean grupoCompleto(AnimatronicoDTO[] grupo) {
        if (grupo == null || grupo.length == 0) {
            return false;
        }
        for (AnimatronicoDTO animatronico : grupo) {
            if (animatronico == null || animatronico.getTipo() == null || animatronico.getHabilidades() == null
                    || animatronico.getHabilidades().length == 0) {
                return false;
            }
        }
        return true;
    }

    private List<JugadorDTO> convertirJugadoresADTO() {
        List<JugadorDTO> dtos = new ArrayList<>();
        for (JugadorLobbyDTO jugador : jugadores.values()) {
            dtos.add(new JugadorDTO(
                    jugador.getId(),
                    jugador.getNombre(),
                    jugador.getAvatar(),
                    jugador.getGrupo(),
                    false,
                    jugador.getEquipo()
            ));
        }
        return dtos;
    }

    private Animatronico[] mapearGrupoDTOaEntidades(AnimatronicoDTO[] grupoDto) {
        if (grupoDto == null) {
            return new Animatronico[0];
        }
        Animatronico[] grupo = new Animatronico[grupoDto.length];
        for (int i = 0; i < grupoDto.length; i++) {
            AnimatronicoDTO aDto = grupoDto[i];
            if (aDto != null) {
                grupo[i] = new Animatronico(
                        aDto.getIdAnimatronico(),
                        aDto.isTurnoAnimatronico(),
                        aDto.getTipo(),
                        aDto.getFuerza(),
                        aDto.getArmadura(),
                        aDto.getVidaActual(),
                        aDto.getVidaTotal(),
                        mapearHabilidadesDTOaEntidades(aDto.getHabilidades())
                );
            }
        }
        return grupo;
    }

    private Habilidad[] mapearHabilidadesDTOaEntidades(HabilidadDTO[] habilidadesDto) {
        if (habilidadesDto == null) {
            return new Habilidad[0];
        }
        Habilidad[] habilidades = new Habilidad[habilidadesDto.length];
        for (int i = 0; i < habilidadesDto.length; i++) {
            HabilidadDTO hDto = habilidadesDto[i];
            if (hDto != null) {
                habilidades[i] = new Habilidad(hDto.getPoder(), hDto.getTipo(), hDto.getDescripcion());
            }
        }
        return habilidades;
    }
}
