package org.dtos;

import org.dtos.GrupoFabricaDTO;
import org.dtos.IDTO;

public class SeleccionarGrupoServidorDTO implements IDTO {
    private final String idJugador;
    private final GrupoFabricaDTO grupo;

    public SeleccionarGrupoServidorDTO(String idJugador, GrupoFabricaDTO grupo) {
        this.idJugador = idJugador;
        this.grupo = grupo;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public GrupoFabricaDTO getGrupo() {
        return grupo;
    }
}
