package org.fachada;

import org.dtos.AtaqueDTO;
import org.dtos.EquiposDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.entidades.Juego;

public class FachadaJuego implements IFachadaJuego {
    private final Juego juego;

    public FachadaJuego() {
        this(new Juego());
    }

    public FachadaJuego(Juego juego) {
        if (juego == null) {
            throw new IllegalArgumentException("La entidad principal del juego no puede ser nula.");
        }
        this.juego = juego;
    }

    @Override
    public ResultadoAtaqueDTO iniciarPartida(EquiposDTO equipos) {
        return juego.iniciarPartida(equipos);
    }

    @Override
    public ResultadoAtaqueDTO atacar(AtaqueDTO ataque) {
        return juego.atacar(ataque);
    }
}