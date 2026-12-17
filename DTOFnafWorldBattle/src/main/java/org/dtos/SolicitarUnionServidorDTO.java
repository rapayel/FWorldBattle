package org.dtos;

/**
 * 
 * @author lagar
 */
public class SolicitarUnionServidorDTO implements IDTO {
    private final String nombre;
    private final byte[] avatar;

    public SolicitarUnionServidorDTO(String nombre, byte[] avatar) {
        this.nombre = nombre;
        this.avatar = avatar != null ? avatar.clone() : null;
    }

    public String getNombre() {
        return nombre;
    }

    public byte[] getAvatar() {
        return avatar != null ? avatar.clone() : null;
    }
}
