package org.fachada;

import java.util.List;
import org.dtos.AtaqueDTO;
import org.dtos.EstadoLobbyDTO;
import org.dtos.GrupoFabricaDTO;
import org.dtos.JugadorLobbyDTO;
import org.dtos.LobbyDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.entidades.Lobby;
import org.enums.Equipo;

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
    public String crearPartida(String nombre, byte[] avatar, String rutaCancion, String rutaCampo) {
        return lobby.crearPartida(nombre, avatar, rutaCancion, rutaCampo);
    }

    @Override
    public String solicitarUnion(String nombre, byte[] avatar) {
        return lobby.solicitarUnion(nombre, avatar);
    }

    @Override
    public void resolverSolicitudUnion(String idAnfitrion, String idSolicitud, boolean aceptar) {
        lobby.resolverSolicitudUnion(idAnfitrion, idSolicitud, aceptar);
    }

    @Override
    public void seleccionarEquipo(String idJugador, Equipo equipo) {
        lobby.seleccionarEquipo(idJugador, equipo);
    }

    @Override
    public void seleccionarGrupo(String idJugador, GrupoFabricaDTO grupo) {
        lobby.seleccionarGrupo(idJugador, grupo);
    }

    @Override
    public void marcarListo(String idJugador, boolean listo) {
        lobby.marcarListo(idJugador, listo);
    }

    @Override
    public List<JugadorLobbyDTO> obtenerSolicitudesPendientes(String idJugador) {
        return lobby.obtenerSolicitudesPendientes(idJugador);
    }

    @Override
    public EstadoLobbyDTO obtenerEstado() {
        return lobby.obtenerEstado();
    }

    @Override
    public LobbyDTO obtenerLobby() {
        return lobby.obtenerLobby();
    }

    @Override
    public ResultadoAtaqueDTO obtenerResultadoPartida() {
        return lobby.obtenerResultadoPartida();
    }

    @Override
    public ResultadoAtaqueDTO iniciarPartida(String idAnfitrion) {
        return lobby.iniciarPartida(idAnfitrion);
    }

    @Override
    public ResultadoAtaqueDTO atacar(AtaqueDTO ataque) {
        return lobby.atacar(ataque);
    }
}