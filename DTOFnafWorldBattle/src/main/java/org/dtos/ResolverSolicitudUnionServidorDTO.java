package org.dtos;

/**
 * 
 * @author lagar
 */
public class ResolverSolicitudUnionServidorDTO implements IDTO {
    private final String idAnfitrion;
    private final String idSolicitud;
    private final boolean aceptar;

    public ResolverSolicitudUnionServidorDTO(String idAnfitrion, String idSolicitud, boolean aceptar) {
        this.idAnfitrion = idAnfitrion;
        this.idSolicitud = idSolicitud;
        this.aceptar = aceptar;
    }

    public String getIdAnfitrion() {
        return idAnfitrion;
    }

    public String getIdSolicitud() {
        return idSolicitud;
    }

    public boolean isAceptar() {
        return aceptar;
    }
}
