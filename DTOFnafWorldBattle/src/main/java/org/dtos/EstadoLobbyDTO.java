package org.dtos;

import org.enums.ErrorLobby;
import java.util.List;

/**
 * 
 * @author lagar
 */
public class EstadoLobbyDTO implements IDTO {
    private final List<JugadorDTO> jugadores;
    private final boolean inicializada;
    private final boolean puedeIniciar;
    private final int minimoJugadores;
    private final int maximoJugadores;
    private final ErrorLobby error;
    
    public EstadoLobbyDTO(List<JugadorDTO> jugadores, boolean inicializada, boolean puedeIniciar, int minimoJugadores, int maximoJugadores) {
        this(jugadores, inicializada, puedeIniciar, minimoJugadores, maximoJugadores, null);
    }

    public EstadoLobbyDTO(
        List<JugadorDTO> jugadores, 
        boolean inicializada, 
        boolean puedeIniciar, 
        int minimoJugadores, 
        int maximoJugadores, 
        ErrorLobby error
    ) {
        this.jugadores = jugadores;
        this.inicializada = inicializada;
        this.puedeIniciar = puedeIniciar;
        this.minimoJugadores = minimoJugadores;
        this.maximoJugadores = maximoJugadores;
        this.error = error;
    }
    
    public List<JugadorDTO> getJugadores() { return jugadores; }
    public boolean isInicializada() { return inicializada; }
    public boolean isPuedeIniciar() { return puedeIniciar; }
    public int getMinimoJugadores() { return minimoJugadores; }
    public int getMaximoJugadores() { return maximoJugadores; }
    public ErrorLobby getError() { return error; }
}