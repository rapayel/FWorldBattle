/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package org.fachada;

import org.dtos.AtaqueDTO;
import org.dtos.EquiposDTO;
import org.dtos.ResultadoAtaqueDTO;

/**
 *
 * @author lagar
 */
public interface IFachadaJuego {
    public ResultadoAtaqueDTO iniciarPartida(EquiposDTO equipos);
    public ResultadoAtaqueDTO atacar(AtaqueDTO ataque);
}
