package org.dtos;

import java.util.ArrayList;
import java.util.List;
import org.dtos.EstadoLobbyDTO;
import org.dtos.IDTO;
import org.dtos.JugadorLobbyDTO;
import org.dtos.LobbyDTO;
import org.dtos.ResultadoAtaqueDTO;

public class RespuestaServidorDTO implements IDTO {
    private final boolean exitosa;
    private final String mensaje;
    private final String idJugador;
    private final String idSolicitud;
    private final LobbyDTO lobby;
    private final EstadoLobbyDTO estado;
    private final List<JugadorLobbyDTO> solicitudesPendientes;
    private final ResultadoAtaqueDTO resultadoAtaque;

    public RespuestaServidorDTO(
            boolean exitosa,
            String mensaje,
            String idJugador,
            String idSolicitud,
            LobbyDTO lobby,
            EstadoLobbyDTO estado,
            List<JugadorLobbyDTO> solicitudesPendientes,
            ResultadoAtaqueDTO resultadoAtaque) {
        this.exitosa = exitosa;
        this.mensaje = mensaje;
        this.idJugador = idJugador;
        this.idSolicitud = idSolicitud;
        this.lobby = lobby;
        this.estado = estado;
        this.solicitudesPendientes = solicitudesPendientes != null
                ? new ArrayList<>(solicitudesPendientes)
                : new ArrayList<>();
        this.resultadoAtaque = resultadoAtaque;
    }

    public boolean isExitosa() {
        return exitosa;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public String getIdSolicitud() {
        return idSolicitud;
    }

    public LobbyDTO getLobby() {
        return lobby;
    }

    public EstadoLobbyDTO getEstado() {
        return estado;
    }

    public List<JugadorLobbyDTO> getSolicitudesPendientes() {
        return new ArrayList<>(solicitudesPendientes);
    }

    public ResultadoAtaqueDTO getResultadoAtaque() {
        return resultadoAtaque;
    }
}
