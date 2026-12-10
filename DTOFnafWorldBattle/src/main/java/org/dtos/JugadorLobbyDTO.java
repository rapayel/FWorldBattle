package org.dtos;

import org.enums.Equipo;
import org.enums.ErrorLobby;


/**
 * @author lagar
 */
public class JugadorLobbyDTO implements IDTO {
    private final String id;
    private final String nombre;
    private final byte[] avatar; 
    private final Equipo equipo;
    private final AnimatronicoDTO[] grupo;
    private final boolean listo;
    private final ErrorLobby error;
    private final AnimatronicoDTO[] animatronicosDisponibles;

    public JugadorLobbyDTO(String id, String nombre, byte[] avatar, Equipo equipo, AnimatronicoDTO[] grupo, boolean listo) {
        this(id, nombre, avatar, equipo, grupo, listo, null, new AnimatronicoDTO[0]);
    }

    public JugadorLobbyDTO(
        String id, 
        String nombre, 
        byte[] avatar, 
        Equipo equipo, 
        AnimatronicoDTO[] grupo, 
        boolean listo, 
        ErrorLobby error,
        AnimatronicoDTO[] animatronicosDisponibles
    ) {
        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
        this.equipo = equipo;
        this.grupo = grupo;
        this.listo = listo;
        this.error = error;
        this.animatronicosDisponibles = animatronicosDisponibles != null ? animatronicosDisponibles : new AnimatronicoDTO[0];
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public byte[] getAvatar() { return avatar; }
    public Equipo getEquipo() { return equipo; }
    public AnimatronicoDTO[] getGrupo() { return grupo; }
    public boolean isListo() { return listo; }
    public ErrorLobby getError() { return error; }
    public AnimatronicoDTO[] getAnimatronicosDisponibles() { return animatronicosDisponibles; }
}