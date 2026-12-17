package org.dtos;

/**
 * 
 * @author lagar
 */
public class ParticipanteDTO implements IDTO {
    private final JugadorDTO jugador;
    private final AnimatronicoDTO animatronico;
 
    public ParticipanteDTO(
        JugadorDTO jugador, 
        AnimatronicoDTO animatronico
    ) {
        this.jugador = jugador;
        this.animatronico = animatronico;
    }
 
    public JugadorDTO getJugador() { return jugador; }
    public AnimatronicoDTO getAnimatronico() { return animatronico; }
}
