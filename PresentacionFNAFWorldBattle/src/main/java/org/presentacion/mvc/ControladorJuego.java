package org.presentacion.mvc;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.dtos.AtaqueDTO;
import org.dtos.ConsultarLobbyServidorDTO;
import org.dtos.CrearPartidaServidorDTO;
import org.dtos.GrupoFabricaDTO;
import org.dtos.IniciarPartidaServidorDTO;
import org.dtos.MarcarListoServidorDTO;
import org.dtos.ResolverSolicitudUnionServidorDTO;
import org.dtos.SeleccionarEquipoServidorDTO;
import org.dtos.SeleccionarGrupoServidorDTO;
import org.dtos.SolicitarUnionServidorDTO;
import org.dtos.SolicitudAnimatronicoFabricaDTO;
import org.enums.Equipo;
import org.enums.TipoAnimatronico;
import org.enums.TipoHabilidad;
import org.presentacion.interfaces.IInterpretadorJuego;

public class ControladorJuego {
    private final ModeloJuego modelo;
    private final IInterpretadorJuego interpretador;

    public ControladorJuego(ModeloJuego modelo, IInterpretadorJuego interpretador) {
        if (modelo == null || interpretador == null) {
            throw new IllegalArgumentException("El modelo y el interpretador son obligatorios.");
        }
        this.modelo = modelo;
        this.interpretador = interpretador;
    }

    public void crearPartida(String host, int puerto, String nombre, byte[] avatar,
            String rutaMusica, String rutaCampo) {
        modelo.establecerRol(null, true);
        ejecutar(host, puerto, new CrearPartidaServidorDTO(nombre, avatar, rutaMusica, rutaCampo));
    }

    public void solicitarUnion(String host, int puerto, String nombre, byte[] avatar) {
        modelo.establecerRol(null, false);
        ejecutar(host, puerto, new SolicitarUnionServidorDTO(nombre, avatar));
    }

    public void resolverSolicitudUnion(String idSolicitud, boolean aceptar) {
        String idAnfitrion = modelo.getIdJugador();
        if (!modelo.esAnfitrion() || idAnfitrion == null) {
            modelo.informarError("Solo el anfitrion puede resolver solicitudes.");
            return;
        }
        enviar(new ResolverSolicitudUnionServidorDTO(idAnfitrion, idSolicitud, aceptar));
    }

    public void seleccionarEquipo(Equipo equipo) {
        String idJugador = exigirIdJugador();
        if (idJugador != null) {
            enviar(new SeleccionarEquipoServidorDTO(idJugador, equipo));
        }
    }

    public void seleccionarGrupo(List<TipoAnimatronico> tipos) {
        String idJugador = exigirIdJugador();
        if (idJugador == null) {
            return;
        }
        List<SolicitudAnimatronicoFabricaDTO> solicitudes = new ArrayList<>();
        for (TipoAnimatronico tipo : tipos) {
            solicitudes.add(new SolicitudAnimatronicoFabricaDTO(tipo));
        }
        enviar(new SeleccionarGrupoServidorDTO(idJugador, new GrupoFabricaDTO(solicitudes)));
    }

    public void marcarListo(boolean listo) {
        String idJugador = exigirIdJugador();
        if (idJugador != null) {
            enviar(new MarcarListoServidorDTO(idJugador, listo));
        }
    }

    public void iniciarPartida() {
        String idAnfitrion = exigirIdJugador();
        if (idAnfitrion != null) {
            enviar(new IniciarPartidaServidorDTO(idAnfitrion));
        }
    }

    public void atacar(String idAnimatronico, TipoHabilidad habilidad) {
        String idJugador = exigirIdJugador();
        if (idJugador != null) {
            enviar(new AtaqueDTO(idJugador, idAnimatronico, habilidad));
        }
    }

    public void consultarLobby() {
        String idJugador = modelo.getIdJugador();
        if (idJugador != null) {
            enviar(new ConsultarLobbyServidorDTO(idJugador));
        }
    }

    public void cerrarConexion() {
        try {
            interpretador.close();
        } catch (IOException e) {
            modelo.informarError("No se pudo cerrar la conexion: " + e.getMessage());
        }
    }

    private void ejecutar(String host, int puerto, org.dtos.IDTO solicitud) {
        try {
            interpretador.conectar(host, puerto);
            interpretador.enviar(solicitud);
        } catch (IOException | IllegalArgumentException e) {
            modelo.informarError("No se pudo comunicar con el servidor: " + e.getMessage());
        }
    }

    private void enviar(org.dtos.IDTO solicitud) {
        try {
            interpretador.enviar(solicitud);
        } catch (IOException | IllegalArgumentException e) {
            modelo.informarError("No se pudo enviar la solicitud: " + e.getMessage());
        }
    }

    private String exigirIdJugador() {
        String idJugador = modelo.getIdJugador();
        if (idJugador == null) {
            modelo.informarError("Primero debes conectarte a una partida.");
        }
        return idJugador;
    }
}
