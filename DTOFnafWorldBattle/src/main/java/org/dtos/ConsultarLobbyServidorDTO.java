package org.dtos;

/**
 * 
 * @author lagar
 */
public class ConsultarLobbyServidorDTO implements IDTO {
    private final String idJugador;

    public ConsultarLobbyServidorDTO(String idJugador) {
        this.idJugador = idJugador;
    }

    public String getIdJugador() {
        return idJugador;
    }
}
