package org.entidades;

import org.dtos.AtaqueDTO;
import org.dtos.EquiposDTO;
import org.dtos.ResultadoAtaqueDTO;

public class Juego {
    private BatallaCampo batallaCampo;

    public ResultadoAtaqueDTO iniciarPartida(EquiposDTO equipos) {
        Lobby lobby = new Lobby(equipos);
        batallaCampo = lobby.iniciarPartida();
        return batallaCampo.construirResultado();
    }

    public ResultadoAtaqueDTO atacar(AtaqueDTO ataque) {
        if (batallaCampo == null) {
            throw new IllegalStateException("La partida debe iniciarse antes de atacar.");
        }
        return batallaCampo.atacar(ataque);
    }
}