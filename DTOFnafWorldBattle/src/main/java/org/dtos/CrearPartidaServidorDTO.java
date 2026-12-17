package org.dtos;

/**
 * 
 * @author lagar
 */
public class CrearPartidaServidorDTO implements IDTO {
    private final String nombre;
    private final byte[] avatar;
    private final String rutaCancion;
    private final String rutaCampo;

    public CrearPartidaServidorDTO(String nombre, byte[] avatar, String rutaCancion, String rutaCampo) {
        this.nombre = nombre;
        this.avatar = avatar != null ? avatar.clone() : null;
        this.rutaCancion = rutaCancion;
        this.rutaCampo = rutaCampo;
    }

    public String getNombre() {
        return nombre;
    }

    public byte[] getAvatar() {
        return avatar != null ? avatar.clone() : null;
    }

    public String getRutaCancion() {
        return rutaCancion;
    }

    public String getRutaCampo() {
        return rutaCampo;
    }
}
