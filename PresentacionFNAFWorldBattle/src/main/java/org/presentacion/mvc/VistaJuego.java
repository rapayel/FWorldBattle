 package org.presentacion.mvc;

import org.presentacion.mvc.paneles.BotonMusica;
import org.presentacion.mvc.paneles.PanelBatalla;
import org.presentacion.mvc.paneles.PanelInicio;
import org.presentacion.mvc.paneles.PanelLobby;
import org.presentacion.mvc.paneles.PanelTitulo;
import org.presentacion.mvc.paneles.Teclado;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.JToggleButton;
import org.dtos.RespuestaServidorDTO;
import org.enums.Equipo;
import org.enums.TipoAnimatronico;
import org.enums.TipoHabilidad;
import org.fnafworld.sonido.IAudioManager;
import org.presentacion.interfaces.IModeloJuego;
import org.presentacion.interfaces.Observador;

/**
 * 
 * @author lagar
 */
public class VistaJuego extends JFrame implements Observador {
    private static final String TITULO = "titulo";
    private static final String INICIO = "inicio";
    private static final String LOBBY = "lobby";
    private static final String BATALLA = "batalla";
    private static final int INTERVALO_RECUPERACION_MS = 5000;

    private final ControladorJuego controlador;
    private final IAudioManager audio;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final JToggleButton muteMusica = new BotonMusica();
    private final PanelTitulo panelTitulo = new PanelTitulo(this::mostrarInicio);
    private final PanelInicio panelInicio = new PanelInicio(this);
    private final PanelLobby panelLobby = new PanelLobby(this);
    private final PanelBatalla panelBatalla = new PanelBatalla(this);
    private final Timer actualizadorEstado;
    private String musicaActual;
    private String tarjetaActual = TITULO;
    private boolean recursosCerrados;

    public VistaJuego(ControladorJuego controlador, IAudioManager audio) {
        if (controlador == null || audio == null) {
            throw new IllegalArgumentException("El controlador y el administrador de audio son obligatorios.");
        }
        this.controlador = controlador;
        this.audio = audio;
        setTitle("FNAF World Battle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new java.awt.Dimension(1000, 700));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        contenido.add(panelTitulo, TITULO);
        contenido.add(panelInicio, INICIO);
        contenido.add(panelLobby, LOBBY);
        contenido.add(panelBatalla, BATALLA);
        muteMusica.setSelected(audio.isMusicMuted());
        actualizarTextoMute();
        muteMusica.addActionListener(e -> {
            audio.setMusicMuted(muteMusica.isSelected());
            actualizarTextoMute();
        });
        JLayeredPane capas = new JLayeredPane() {
            @Override
            public void doLayout() {
                contenido.setBounds(0, 0, getWidth(), getHeight());
                muteMusica.setBounds(getWidth() - 56, 10, 44, 44);
            }
        };
        capas.add(contenido, JLayeredPane.DEFAULT_LAYER);
        capas.add(muteMusica, JLayeredPane.PALETTE_LAYER);
        setContentPane(capas);
        tarjetas.show(contenido, TITULO);

        muteMusica.setFocusable(false);
        Teclado.atajo(getRootPane(), java.awt.event.KeyEvent.VK_M, 0, muteMusica::doClick);
        Teclado.atajo(getRootPane(), java.awt.event.KeyEvent.VK_ENTER, 0, () -> {
            if (getFocusOwner() instanceof javax.swing.AbstractButton boton) {
                boton.doClick();
            }
        });
        Teclado.atajo(getRootPane(), java.awt.event.KeyEvent.VK_F1, 0, () ->
                javax.swing.JOptionPane.showMessageDialog(this, """
                        General: M música, Tab cambiar de botón, Enter o Espacio pulsar, F1 ayuda
                        Inicio: flechas elegir, Ctrl+N crear, Ctrl+U unirse, Ctrl+E escuchar
                        Sala: 1 sala, 2 animatrónicos (flechas), G guardar, L listo, I iniciar
                              C cambiar equipo, A aceptar, R rechazar, F5 actualizar
                        Batalla: 1, 2, 3 usar habilidad""", "Controles", javax.swing.JOptionPane.PLAIN_MESSAGE));

        actualizadorEstado = new Timer(INTERVALO_RECUPERACION_MS, e -> controlador.consultarLobby());
        actualizadorEstado.setInitialDelay(INTERVALO_RECUPERACION_MS);
        actualizarMusica("/musica/TittleTheme.wav");
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarRecursos();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                cerrarRecursos();
            }
        });
    }

    private void cerrarRecursos() {
        if (recursosCerrados) {
            return;
        }
        recursosCerrados = true;
        actualizadorEstado.stop();
        controlador.cerrarConexion();
        audio.stopMusic();
    }

    public void crearPartida(String host, int puerto, String nombre, byte[] avatar,
            String rutaMusica, String rutaCampo) {
        controlador.crearPartida(host, puerto, nombre, avatar, rutaMusica, rutaCampo);
        actualizadorEstado.start();
    }

    private void mostrarInicio() {
        tarjetaActual = INICIO;
        tarjetas.show(contenido, tarjetaActual);
    }

    public void solicitarUnion(String host, int puerto, String nombre, byte[] avatar) {
        controlador.solicitarUnion(host, puerto, nombre, avatar);
        actualizadorEstado.start();
    }

    public void resolverSolicitudUnion(String idSolicitud, boolean aceptar) {
        controlador.resolverSolicitudUnion(idSolicitud, aceptar);
    }

    public void seleccionarEquipo(Equipo equipo) {
        controlador.seleccionarEquipo(equipo);
    }

    public void seleccionarGrupo(java.util.List<TipoAnimatronico> tipos) {
        controlador.seleccionarGrupo(tipos);
    }

    public void marcarListo(boolean listo) {
        controlador.marcarListo(listo);
    }

    public void iniciarPartida() {
        controlador.iniciarPartida();
    }

    public void atacar(String idAnimatronico, TipoHabilidad habilidad) {
        controlador.atacar(idAnimatronico, habilidad);
    }

    public void consultarLobby() {
        controlador.consultarLobby();
    }

    @Override
    public void update(IModeloJuego modelo) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizarVista(modelo));
        } else {
            actualizarVista(modelo);
        }
    }

    private void actualizarVista(IModeloJuego modelo) {
        RespuestaServidorDTO respuesta = modelo.getRespuesta();
        String error = modelo.getError();
        if (respuesta != null && respuesta.getLobby() != null
                && respuesta.getLobby().getUrlMusica() != null) {
            actualizarMusica(respuesta.getLobby().getUrlMusica());
        }

        if (respuesta != null && respuesta.getEstado() != null
                && respuesta.getEstado().isInicializada()) {
            tarjetaActual = BATALLA;
            panelBatalla.actualizar(respuesta, modelo.getIdJugador(), error);
        } else if (respuesta != null && respuesta.getLobby() != null
                && !respuesta.getLobby().getJugadores().isEmpty()) {
            tarjetaActual = LOBBY;
            panelLobby.actualizar(respuesta, modelo.getIdJugador(), modelo.esAnfitrion(), error);
        } else {
            tarjetaActual = INICIO;
            panelInicio.actualizarEstado(error);
        }
        tarjetas.show(contenido, tarjetaActual);
    }

    private void actualizarMusica(String ruta) {
        if (ruta == null || ruta.isBlank() || ruta.equals(musicaActual)) {
            return;
        }
        audio.loadMusic(ruta);
        audio.playMusicLoop();
        musicaActual = ruta;
    }

    private void actualizarTextoMute() {
        muteMusica.setToolTipText(muteMusica.isSelected() ? "Activar música" : "Silenciar música");
    }

    public void atenuarMusica(boolean muestraSonando) {
        if (audio != null) {
            audio.setMusicMuted(muestraSonando || muteMusica.isSelected());
            muteMusica.setEnabled(!muestraSonando);
            muteMusica.setToolTipText(muestraSonando
                    ? "Detén la muestra para usar este botón" : null);
            if (!muestraSonando) {
                actualizarTextoMute();
            }
        }
    }

    public void mostrar() {
        setVisible(true);
    }
}