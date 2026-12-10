package org.traductor;

import java.util.ArrayList;
import org.dtos.AtaqueDTO;
import org.dtos.IDTO;
import org.fachada.FachadaJuego;
import org.fachada.IFachadaJuego;
import org.dtos.ConsultarLobbyServidorDTO;
import org.dtos.CrearPartidaServidorDTO;
import org.dtos.IniciarPartidaServidorDTO;
import org.dtos.MarcarListoServidorDTO;
import org.dtos.ResolverSolicitudUnionServidorDTO;
import org.dtos.RespuestaServidorDTO;
import org.dtos.SeleccionarEquipoServidorDTO;
import org.dtos.SeleccionarGrupoServidorDTO;
import org.dtos.SolicitarUnionServidorDTO;

public class ProcesadorSolicitudesServidor {
    private final IFachadaJuego fachada;

    public ProcesadorSolicitudesServidor() {
        this(new FachadaJuego());
    }

    public ProcesadorSolicitudesServidor(IFachadaJuego fachada) {
        if (fachada == null) {
            throw new IllegalArgumentException("La fachada del servidor no puede ser nula.");
        }
        this.fachada = fachada;
    }

    public byte[] procesar(byte[] datos) {
        return Serealizador.objetoABytes(procesar(Serealizador.bytesAObjeto(datos)));
    }

    public RespuestaServidorDTO procesar(IDTO solicitud) {
        String idJugador = null;
        String idSolicitud = null;
        try {
            if (solicitud instanceof CrearPartidaServidorDTO crear) {
                idJugador = fachada.crearPartida(
                        crear.getNombre(),
                        crear.getAvatar(),
                        crear.getRutaCancion(),
                        crear.getRutaCampo()
                );
                return respuesta(true, "Partida creada.", idJugador, null, null, idJugador);
            }
            if (solicitud instanceof SolicitarUnionServidorDTO unir) {
                idSolicitud = fachada.solicitarUnion(unir.getNombre(), unir.getAvatar());
                return respuesta(true, "Solicitud enviada al anfitrion.", idSolicitud, idSolicitud, null, null);
            }
            if (solicitud instanceof ResolverSolicitudUnionServidorDTO resolver) {
                fachada.resolverSolicitudUnion(
                        resolver.getIdAnfitrion(),
                        resolver.getIdSolicitud(),
                        resolver.isAceptar()
                );
                return respuesta(
                        true,
                        resolver.isAceptar() ? "Solicitud aceptada." : "Solicitud rechazada.",
                        null,
                        resolver.getIdSolicitud(),
                        null,
                        resolver.getIdAnfitrion()
                );
            }
            if (solicitud instanceof SeleccionarEquipoServidorDTO seleccionarEquipo) {
                fachada.seleccionarEquipo(seleccionarEquipo.getIdJugador(), seleccionarEquipo.getEquipo());
                return respuesta(true, "Equipo actualizado.", seleccionarEquipo.getIdJugador(), null, null,
                        seleccionarEquipo.getIdJugador());
            }
            if (solicitud instanceof SeleccionarGrupoServidorDTO seleccionarGrupo) {
                fachada.seleccionarGrupo(seleccionarGrupo.getIdJugador(), seleccionarGrupo.getGrupo());
                return respuesta(true, "Grupo actualizado.", seleccionarGrupo.getIdJugador(), null, null,
                        seleccionarGrupo.getIdJugador());
            }
            if (solicitud instanceof MarcarListoServidorDTO marcarListo) {
                fachada.marcarListo(marcarListo.getIdJugador(), marcarListo.isListo());
                return respuesta(true, "Estado de disponibilidad actualizado.", marcarListo.getIdJugador(), null,
                        null, marcarListo.getIdJugador());
            }
            if (solicitud instanceof IniciarPartidaServidorDTO iniciar) {
                return respuesta(
                        true,
                        "Partida iniciada.",
                        iniciar.getIdAnfitrion(),
                        null,
                        fachada.iniciarPartida(iniciar.getIdAnfitrion()),
                        iniciar.getIdAnfitrion()
                );
            }
            if (solicitud instanceof AtaqueDTO ataque) {
                return respuesta(
                        true,
                        "Ataque procesado.",
                        ataque.getIdJugador(),
                        null,
                        fachada.atacar(ataque),
                        ataque.getIdJugador()
                );
            }
            if (solicitud instanceof ConsultarLobbyServidorDTO consultar) {
                return respuesta(true, "Estado consultado.", consultar.getIdJugador(), null,
                        fachada.obtenerResultadoPartida(),
                        consultar.getIdJugador());
            }
            throw new IllegalArgumentException("El tipo de solicitud no es compatible con el servidor.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return respuesta(false, e.getMessage(), idJugador, idSolicitud, null, null);
        }
    }

    private RespuestaServidorDTO respuesta(
            boolean exitosa,
            String mensaje,
            String idJugador,
            String idSolicitud,
            org.dtos.ResultadoAtaqueDTO resultadoAtaque,
            String idSolicitante) {
        return new RespuestaServidorDTO(
                exitosa,
                mensaje,
                idJugador,
                idSolicitud,
                fachada.obtenerLobby(),
                fachada.obtenerEstado(),
                idSolicitante != null
                        ? fachada.obtenerSolicitudesPendientes(idSolicitante)
                        : new ArrayList<>(),
                resultadoAtaque
        );
    }
}
