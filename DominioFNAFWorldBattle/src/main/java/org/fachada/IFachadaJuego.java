/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package org.fachada;

import java.util.List;
import org.dtos.AtaqueDTO;
import org.dtos.EstadoLobbyDTO;
import org.dtos.GrupoFabricaDTO;
import org.dtos.JugadorLobbyDTO;
import org.dtos.LobbyDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.enums.Equipo;

/**
 *
 * @author lagar
 */
public interface IFachadaJuego {
    String crearPartida(String nombre, byte[] avatar, String rutaCancion, String rutaCampo);
    String solicitarUnion(String nombre, byte[] avatar);
    void resolverSolicitudUnion(String idAnfitrion, String idSolicitud, boolean aceptar);
    void seleccionarEquipo(String idJugador, Equipo equipo);
    void seleccionarGrupo(String idJugador, GrupoFabricaDTO grupo);
    void marcarListo(String idJugador, boolean listo);
    List<JugadorLobbyDTO> obtenerSolicitudesPendientes(String idJugador);
    EstadoLobbyDTO obtenerEstado();
    LobbyDTO obtenerLobby();
    ResultadoAtaqueDTO obtenerResultadoPartida();
    ResultadoAtaqueDTO iniciarPartida(String idAnfitrion);
    ResultadoAtaqueDTO atacar(AtaqueDTO ataque);
}
