package org.dtos;

import org.dtos.IDTO;

public class ConsultarLobbyServidorDTO implements IDTO {
    private final String idJugador;

    public ConsultarLobbyServidorDTO(String idJugador) {
        this.idJugador = idJugador;
    }

    public String getIdJugador() {
        return idJugador;
    }
}
