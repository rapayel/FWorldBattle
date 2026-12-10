package org.dtos;

import org.dtos.IDTO;

public class IniciarPartidaServidorDTO implements IDTO {
    private final String idAnfitrion;

    public IniciarPartidaServidorDTO(String idAnfitrion) {
        this.idAnfitrion = idAnfitrion;
    }

    public String getIdAnfitrion() {
        return idAnfitrion;
    }
}
