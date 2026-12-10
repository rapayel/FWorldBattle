package org.entidades;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

public class Lobby {
    public static final int MINIMO_JUGADORES = 2;
    public static final int MAXIMO_JUGADORES = 4;

    private final Map<String, JugadorLobbyDTO> jugadores;
    private final Fabrica fabrica;
    private String urlCampo;
    private String urlMusica;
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
        this.urlCampo = lobbyDTO.getUrlCampo();
        this.urlMusica = lobbyDTO.getUrlMusica();
        this.inicializada = false;
        this.fabrica = new Fabrica();
        this.batallaCampo = null;

        if (lobbyDTO.getJugadores() != null) {
            for (JugadorLobbyDTO jugador : lobbyDTO.getJugadores()) {
                unirJugador(jugador);
            }
        }
    }

    public Lobby(EquiposDTO equiposDTO) {
        this(convertirEquiposALobby(equiposDTO));
    }

    public void unirJugador(JugadorLobbyDTO jugador) {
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

    public void registrarGrupo(GrupoJugadorLobbyDTO grupo) {
        validarLobbyAbierto();
        if (grupo == null || grupo.getIdJugador() == null || !jugadores.containsKey(grupo.getIdJugador())) {
            throw new IllegalArgumentException("No existe el jugador para registrar el grupo.");
        }

        JugadorLobbyDTO jugador = jugadores.get(grupo.getIdJugador());
        jugadores.put(jugador.getId(), new JugadorLobbyDTO(
                jugador.getId(),
                jugador.getNombre(),
                jugador.getAvatar(),
                jugador.getEquipo(),
                grupo.getGrupo(),
                grupo.isListo()
        ));
    }

    public ResultadoAtaqueDTO iniciarPartida() {
        validarPuedeIniciar();
        inicializada = true;
        batallaCampo = new BatallaCampo(crearJugadoresParaBatalla(), urlCampo, urlMusica);
        return construirResultado();
    }

    public ResultadoAtaqueDTO iniciarPartida(EquiposDTO equiposDTO) {
        Lobby configurado = new Lobby(equiposDTO);
        jugadores.clear();
        jugadores.putAll(configurado.jugadores);
        urlCampo = configurado.urlCampo;
        urlMusica = configurado.urlMusica;
        inicializada = false;
        batallaCampo = null;
        return iniciarPartida();
    }

    public ResultadoAtaqueDTO atacar(AtaqueDTO ataque) {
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

    public EstadoLobbyDTO obtenerEstado() {
        return new EstadoLobbyDTO(
                convertirJugadoresADTO(),
                inicializada,
                puedeIniciar(),
                MINIMO_JUGADORES,
                MAXIMO_JUGADORES
        );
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

    private void validarPuedeIniciar() {
        if (!puedeIniciar()) {
            throw new IllegalStateException("La partida requiere de 2 a 4 jugadores, todos listos y con grupos completos.");
        }
    }

    private boolean puedeIniciar() {
        return !inicializada
                && jugadores.size() >= MINIMO_JUGADORES
                && jugadores.size() <= MAXIMO_JUGADORES
                && todosListos()
                && todosConGrupoCompleto();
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
