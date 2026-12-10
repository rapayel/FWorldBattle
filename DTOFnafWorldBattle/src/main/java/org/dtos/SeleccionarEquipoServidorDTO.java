package org.dtos;

import org.dtos.IDTO;
import org.enums.Equipo;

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
