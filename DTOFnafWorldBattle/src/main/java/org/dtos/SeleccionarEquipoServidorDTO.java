package org.dtos;

import org.enums.Equipo;

/**
 * 
 * @author lagar
 */
public class SeleccionarEquipoServidorDTO implements IDTO {
    private final String idJugador;
    private final Equipo equipo;

    public SeleccionarEquipoServidorDTO(String idJugador, Equipo equipo) {
        this.idJugador = idJugador;
        this.equipo = equipo;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public Equipo getEquipo() {
        return equipo;
    }
}
