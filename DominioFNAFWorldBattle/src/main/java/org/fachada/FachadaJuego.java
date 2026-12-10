package org.fachada;

import org.dtos.AtaqueDTO;
import org.dtos.EquiposDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.entidades.Lobby;

public class FachadaJuego implements IFachadaJuego {
    private final Lobby lobby;

    public FachadaJuego() {
        this(new Lobby());
    }

    public FachadaJuego(Lobby lobby) {
        if (lobby == null) {
            throw new IllegalArgumentException("La entidad principal del juego no puede ser nula.");
        }
        this.lobby = lobby;
    }

    @Override
    public ResultadoAtaqueDTO iniciarPartida(EquiposDTO equipos) {
        return lobby.iniciarPartida(equipos);
    }

    @Override
    public ResultadoAtaqueDTO atacar(AtaqueDTO ataque) {
        return lobby.atacar(ataque);
    }
}