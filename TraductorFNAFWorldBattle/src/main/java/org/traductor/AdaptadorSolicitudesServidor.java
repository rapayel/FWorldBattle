package org.traductor;

import comunes.ContextoConexion;
import comunes.ICanalEmisor;
import comunes.TipoEventoConexion;
import entrada.IReceptorExterno;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.dtos.AtaqueDTO;
import org.dtos.ConsultarLobbyServidorDTO;
import org.dtos.CrearPartidaServidorDTO;
import org.dtos.IDTO;
import org.dtos.IniciarPartidaServidorDTO;
import org.dtos.MarcarListoServidorDTO;
import org.dtos.ResolverSolicitudUnionServidorDTO;
import org.dtos.RespuestaServidorDTO;
import org.dtos.SeleccionarEquipoServidorDTO;
import org.dtos.SeleccionarGrupoServidorDTO;
import org.dtos.SolicitarUnionServidorDTO;

public final class AdaptadorSolicitudesServidor implements IReceptorExterno {
    private final ProcesadorSolicitudesServidor procesador;
    private final ICanalEmisor emisor;
    private final Map<String, String> jugadoresPorCanal = new ConcurrentHashMap<>();

    public AdaptadorSolicitudesServidor(ProcesadorSolicitudesServidor procesador, ICanalEmisor emisor) {
        if (procesador == null || emisor == null) {
            throw new IllegalArgumentException("El procesador y el emisor de canales son obligatorios.");
        }
        this.procesador = procesador;
        this.emisor = emisor;
    }

    @Override
    public void recibir(ContextoConexion contexto) {
        if (contexto.getTipoEvento() == TipoEventoConexion.DESCONECTADO) {
            jugadoresPorCanal.remove(contexto.getCanalId());
            return;
        }
        if (contexto.getTipoEvento() != TipoEventoConexion.MENSAJE) {
            return;
        }

        try {
            IDTO solicitud = Serealizador.bytesAObjeto(contexto.getBytes());
            RespuestaServidorDTO respuesta = procesador.procesar(solicitud);
            emisor.enviar(contexto.getCanalId(), Serealizador.objetoABytes(respuesta));
            if (!respuesta.isExitosa()) {
                return;
            }

            String idJugador = respuesta.getIdJugador();
            if (idJugador != null) {
                jugadoresPorCanal.put(contexto.getCanalId(), idJugador);
            }
            if (esCambioDeEstado(solicitud)) {
                difundirEstadoActual(contexto.getCanalId());
            }
        } catch (IllegalArgumentException | UncheckedIOException | IOException e) {
            System.err.println("[Traductor] No se pudo procesar la solicitud: " + e.getMessage());
        }
    }

    private boolean esCambioDeEstado(IDTO solicitud) {
        return solicitud instanceof AtaqueDTO
                || solicitud instanceof CrearPartidaServidorDTO
                || solicitud instanceof IniciarPartidaServidorDTO
                || solicitud instanceof MarcarListoServidorDTO
                || solicitud instanceof ResolverSolicitudUnionServidorDTO
                || solicitud instanceof SeleccionarEquipoServidorDTO
                || solicitud instanceof SeleccionarGrupoServidorDTO
                || solicitud instanceof SolicitarUnionServidorDTO;
    }

    private void difundirEstadoActual(String canalOrigen) {
        for (Map.Entry<String, String> entrada : jugadoresPorCanal.entrySet()) {
            String canalDestino = entrada.getKey();
            if (canalDestino.equals(canalOrigen)) {
                continue;
            }
            try {
                RespuestaServidorDTO estado = procesador.procesar(
                        new ConsultarLobbyServidorDTO(entrada.getValue()));
                emisor.enviar(canalDestino, Serealizador.objetoABytes(estado));
            } catch (IllegalArgumentException | UncheckedIOException | IOException e) {
                System.err.println("[Traductor] No se pudo actualizar al canal "
                        + canalDestino + ": " + e.getMessage());
            }
        }
    }
}
