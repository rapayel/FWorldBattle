package org.dtos;

import org.enums.TipoHabilidad;

/**
 * 
 * @author lagar
 */
public class HabilidadDTO implements IDTO {
    private final int poder;
    private final TipoHabilidad tipo;
    private final String descripcion;

    public HabilidadDTO(int poder, TipoHabilidad tipo) {
        this(poder, tipo, null);
    }

    public HabilidadDTO(
        int poder, 
        TipoHabilidad tipo, 
        String descripcion
    ) {
        this.poder = poder;
        this.tipo = tipo;
        this.descripcion = descripcion;
    }

    public int getPoder() { return poder; }
    public TipoHabilidad getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
}