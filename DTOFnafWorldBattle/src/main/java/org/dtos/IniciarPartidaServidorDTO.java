package org.dtos;

/**
 * 
 * @author lagar
 */
public class IniciarPartidaServidorDTO implements IDTO {
    private final String idAnfitrion;

    public IniciarPartidaServidorDTO(String idAnfitrion) {
        this.idAnfitrion = idAnfitrion;
    }

    public String getIdAnfitrion() {
        return idAnfitrion;
    }
}
