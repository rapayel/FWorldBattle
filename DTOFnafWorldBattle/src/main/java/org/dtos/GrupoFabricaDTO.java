package org.dtos;

import java.util.List;

/**
 * 
 * @author lagar
 */
public class GrupoFabricaDTO implements IDTO {
    private final List<SolicitudAnimatronicoFabricaDTO> animatronicos;

    public GrupoFabricaDTO(List<SolicitudAnimatronicoFabricaDTO> animatronicos) {
        this.animatronicos = animatronicos;
    }

    public List<SolicitudAnimatronicoFabricaDTO> getAnimatronicos() { return animatronicos; }
}