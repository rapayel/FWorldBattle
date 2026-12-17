package org.dtos;

/**
 * 
 * @author lagar
 */
public class MarcarListoServidorDTO implements IDTO {
    private final String idJugador;
    private final boolean listo;

    public MarcarListoServidorDTO(String idJugador, boolean listo) {
        this.idJugador = idJugador;
        this.listo = listo;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public boolean isListo() {
        return listo;
    }
}
