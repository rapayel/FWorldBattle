package org.presentacion.mvc.paneles;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Font;
import java.awt.event.HierarchyEvent;
import java.awt.Cursor;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import org.dtos.AnimatronicoDTO;
import org.dtos.HabilidadDTO;
import org.dtos.JugadorLobbyDTO;
import org.dtos.RespuestaServidorDTO;
import org.enums.Equipo;
import org.enums.TipoAnimatronico;
import org.presentacion.mvc.VistaJuego;

/**
 * 
 * @author lagar
 */
public final class PanelLobby extends JPanel {
    private static final int SOLICITUDES_POR_PAGINA = 4;
    private final VistaJuego vista;
    private final JTabbedPane secciones = new JTabbedPane();
    private final JPanel selectorTipos = new JPanel(new GridLayout(0, 7, 5, 5));
    private final Map<TipoAnimatronico, JToggleButton> botonesTipos =
            new EnumMap<>(TipoAnimatronico.class);
    private final Map<TipoAnimatronico, Ocupacion> propietariosPorTipo =
            new EnumMap<>(TipoAnimatronico.class);
    private final Map<String, Color> coloresPorJugador = new HashMap<>();
    private final Set<TipoAnimatronico> grupoBorrador = new LinkedHashSet<>();
    private final VistaPreviaAnimatronico vistaPrevia = new VistaPreviaAnimatronico();
    private final DefaultListModel<JugadorLobbyDTO> jugadoresModel = new DefaultListModel<>();
    private final JList<JugadorLobbyDTO> jugadores = new JList<>(jugadoresModel);
    private final JPanel solicitudesContenedor = new JPanel();
    private final JPanel panelSolicitudes = new JPanel(new BorderLayout(8, 8));
    private final JButton solicitudesAnterior = new JButton("<");
    private final JButton solicitudesSiguiente = new JButton(">");
    private final JLabel paginaSolicitudes = new JLabel("0 / 0");
    private final List<JButton> botonesSolicitudes = new ArrayList<>();
    private final JComboBox<Equipo> equipos = new JComboBox<>(Equipo.values());
    private final JLabel estado = new JLabel("Esperando actualizacion...");
    private final JButton listo = new JButton("Marcarme listo");
    private final JButton iniciar = new JButton("Iniciar partida");
    private final JButton guardarGrupo = new JButton("Guardar grupo");
    private String ultimoMensajeError;
    private boolean localListo;
    private boolean actualizandoBotones;
    private boolean grupoInicializado;
    private boolean borradorModificado;
    private boolean borradorCambioDesdeEnvio;
    private boolean puedeEditarGrupo;
    private boolean anfitrionActual;
    private Set<TipoAnimatronico> grupoConfirmado = Set.of();
    private Set<TipoAnimatronico> grupoEnviado;
    private int limiteGrupo = 8;
    private Image fondo;
    private List<String> firmasSolicitudes = List.of();
    private List<JugadorLobbyDTO> solicitudesActuales = List.of();
    private int paginaActualSolicitudes;
    private String idJugadorActual;

    public PanelLobby(VistaJuego vista) {
        this.vista = vista;
        setOpaque(false);
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.NOCHE);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        secciones.setBackground(Estilo.NOCHE);

        jugadores.setCellRenderer(crearRenderizadorJugador());
        jugadores.setBackground(Estilo.PANEL);
        jugadores.setVisibleRowCount(4);
        jugadores.setFixedCellHeight(74);
        JLabel solicitudesVacias = new JLabel("No hay solicitudes pendientes.", SwingConstants.CENTER);
        solicitudesVacias.setForeground(new Color(190, 201, 214));
        solicitudesContenedor.add(solicitudesVacias);
        JPanel sala = new JPanel(new GridLayout(1, 2, 12, 0));
        sala.setOpaque(false);
        sala.add(crearSeccion("Jugadores en la sala",
                jugadores, new Dimension(500, 450)));

        selectorTipos.setBackground(Estilo.PANEL);
        for (TipoAnimatronico tipo : TipoAnimatronico.values()) {
            selectorTipos.add(crearBotonTipo(tipo));
        }
        vistaPrevia.mostrar(TipoAnimatronico.values()[0]);
        solicitudesContenedor.setLayout(new GridLayout(0, 1, 0, 8));
        solicitudesContenedor.setBackground(Estilo.PANEL);
        JPanel selectorConVista = new JPanel(new BorderLayout(8, 0));
        selectorConVista.setOpaque(false);
        selectorConVista.add(crearSeccion("Elige tu equipo (el marco muestra al dueño)",
                selectorTipos, new Dimension(850, 500)), BorderLayout.CENTER);
        selectorConVista.add(crearSeccion("Vista previa", vistaPrevia,
                new Dimension(300, 500)), BorderLayout.EAST);
        JPanel tabSolicitudes = crearPanelSolicitudes();
        sala.add(crearSeccion("Solicitudes pendientes", tabSolicitudes,
                new Dimension(500, 450)));
        secciones.addTab("Sala", sala);
        secciones.addTab("Animatrónicos", selectorConVista);
        Estilo.pestanas(secciones);
        secciones.addChangeListener(e -> Estilo.pestanas(secciones));
        add(secciones, BorderLayout.CENTER);

        solicitudesAnterior.addActionListener(e -> cambiarPaginaSolicitudes(-1));
        solicitudesSiguiente.addActionListener(e -> cambiarPaginaSolicitudes(1));

        JPanel pie = new JPanel(new BorderLayout(8, 8));
        pie.setOpaque(false);
        estado.setForeground(Estilo.CREMA);
        estado.setFont(Estilo.texto(Font.BOLD, 14));
        pie.add(estado, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.setOpaque(false);
        JButton cambiarEquipo = new JButton("Cambiar equipo");
        JButton actualizar = new JButton("Actualizar");
        estilizarBoton(cambiarEquipo, Estilo.MORADO);
        estilizarBoton(guardarGrupo, Estilo.MORADO);
        estilizarBoton(listo, Estilo.VERDE);
        estilizarBoton(iniciar, Estilo.ORO);
        estilizarBoton(actualizar, Estilo.BORDE);
        acciones.add(equipos);
        acciones.add(cambiarEquipo);
        acciones.add(guardarGrupo);
        acciones.add(listo);
        acciones.add(iniciar);
        acciones.add(actualizar);
        pie.add(acciones, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);

        cambiarEquipo.addActionListener(e -> vista.seleccionarEquipo((Equipo) equipos.getSelectedItem()));
        Teclado.enfocarAlMostrar(this, this);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_G, 0, guardarGrupo::doClick);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_L, 0, listo::doClick);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_I, 0, iniciar::doClick);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_F5, 0, actualizar::doClick);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_C, 0, () -> {
            if (equipos.isEnabled()) {
                equipos.setSelectedIndex((equipos.getSelectedIndex() + 1) % equipos.getItemCount());
                cambiarEquipo.doClick();
            }
        });
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_A, 0, () -> resolverPrimera(0));
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_R, 0, () -> resolverPrimera(1));
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_1, 0, () -> {
            secciones.setSelectedIndex(0);
            requestFocusInWindow();
        });
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_2, 0, () -> {
            secciones.setSelectedIndex(1);
            javax.swing.SwingUtilities.invokeLater(() -> botonesTipos.values().stream()
                    .filter(Component::isEnabled).findFirst()
                    .ifPresent(JToggleButton::requestFocusInWindow));
        });
        guardarGrupo.addActionListener(e -> guardarGrupo());
        listo.addActionListener(e -> vista.marcarListo(!localListo));
        iniciar.addActionListener(e -> vista.iniciarPartida());
        actualizar.addActionListener(e -> vista.consultarLobby());
    }

    private JToggleButton crearBotonTipo(TipoAnimatronico tipo) {
        JToggleButton boton = new JToggleButton(cargarIcono(tipo));
        boton.setBackground(Estilo.TARJETA);
        boton.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        boton.setPreferredSize(new Dimension(78, 68));
        boton.setToolTipText("Haz clic para seleccionar y ver detalles");
        boton.addActionListener(e -> {
            if (actualizandoBotones) {
                return;
            }
            if (boton.isSelected()) {
                if (grupoBorrador.size() >= limiteGrupo) {
                    actualizarBotonesTipo();
                    estado.setText("Tu equipo permite hasta " + limiteGrupo + " animatronicos.");
                    return;
                }
                grupoBorrador.add(tipo);
            } else {
                grupoBorrador.remove(tipo);
            }
            borradorModificado = !grupoBorrador.equals(grupoConfirmado);
            if (grupoEnviado != null) {
                borradorCambioDesdeEnvio = !grupoBorrador.equals(grupoEnviado);
            }
            actualizarBotonesTipo();
            vistaPrevia.mostrar(tipo);
            actualizarEstadoSeleccion();
        });
        boton.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                vistaPrevia.mostrar(tipo);
                actualizarBotonesTipo();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                actualizarBotonesTipo();
            }
        });
        Teclado.flechas(boton, tipo.ordinal(), 7, (actual, paso) -> {
            TipoAnimatronico[] tipos = TipoAnimatronico.values();
            for (int i = actual + paso; i >= 0 && i < tipos.length; i += paso) {
                if (botonesTipos.get(tipos[i]).isEnabled()) {
                    botonesTipos.get(tipos[i]).requestFocusInWindow();
                    return;
                }
            }
        });
        botonesTipos.put(tipo, boton);
        return boton;
    }

    private void resolverPrimera(int boton) {
        if (botonesSolicitudes.size() > boton) {
            botonesSolicitudes.get(boton).doClick();
        }
    }

    private Icon cargarIcono(TipoAnimatronico tipo) {
        String nombre = AnimatronicoSprite.nombreArchivoIcono(tipo.name());
        java.net.URL recurso = getClass().getResource("/iconos/" + nombre + "_ico.png");
        if (recurso == null) {
            throw new IllegalStateException("No se encontro el icono del animatronico "
                    + tipo.name() + ": /iconos/" + nombre + "_ico.png");
        }
        return new IconoAjustable(new ImageIcon(recurso).getImage());
    }

    private record IconoAjustable(Image imagen) implements Icon {
        private static final int TAMANO_BASE = 32;
        private static final int TAMANO_MAXIMO = 72;

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            int anchoImagen = imagen.getWidth(c);
            int altoImagen = imagen.getHeight(c);
            if (anchoImagen <= 0 || altoImagen <= 0) {
                return;
            }
            Insets margen = ((JComponent) c).getInsets();
            int ancho = c.getWidth() - margen.left - margen.right;
            int alto = c.getHeight() - margen.top - margen.bottom;
            double escala = Math.min(
                    (double) Math.min(ancho, TAMANO_MAXIMO) / anchoImagen,
                    (double) Math.min(alto, TAMANO_MAXIMO) / altoImagen);
            if (escala <= 0) {
                return;
            }
            int w = (int) (anchoImagen * escala);
            int h = (int) (altoImagen * escala);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            if (!c.isEnabled()) {
                g2.setComposite(AlphaComposite.SrcOver.derive(0.4f));
            }
            g2.drawImage(imagen, margen.left + (ancho - w) / 2, margen.top + (alto - h) / 2, w, h, c);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return TAMANO_BASE;
        }

        @Override
        public int getIconHeight() {
            return TAMANO_BASE;
        }
    }

    private JPanel crearPanelSolicitudes() {
        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        navegacion.setOpaque(false);
        estilizarBoton(solicitudesAnterior, Estilo.MORADO);
        estilizarBoton(solicitudesSiguiente, Estilo.MORADO);
        navegacion.add(solicitudesAnterior);
        navegacion.add(paginaSolicitudes);
        navegacion.add(solicitudesSiguiente);
        paginaSolicitudes.setForeground(Color.WHITE);
        panelSolicitudes.setOpaque(false);
        panelSolicitudes.add(navegacion, BorderLayout.NORTH);
        JPanel lista = new JPanel(new BorderLayout());
        lista.setBackground(Estilo.PANEL);
        lista.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        lista.add(solicitudesContenedor, BorderLayout.NORTH);
        panelSolicitudes.add(lista, BorderLayout.CENTER);
        return panelSolicitudes;
    }

    private void actualizarOcupacion(List<JugadorLobbyDTO> miembros, String idJugador) {
        idJugadorActual = idJugador;
        coloresPorJugador.clear();
        propietariosPorTipo.clear();
        int indiceJugador = 0;
        for (JugadorLobbyDTO jugador : miembros) {
            if (jugador == null) {
                continue;
            }
            Color color = PaletaJugadores.color(indiceJugador);
            if (jugador.getId() != null) {
                coloresPorJugador.put(jugador.getId(), color);
            }
            AnimatronicoDTO[] grupo = jugador.getGrupo();
            if (grupo != null) {
                for (AnimatronicoDTO animatronico : grupo) {
                    if (animatronico != null && animatronico.getTipo() != null) {
                        propietariosPorTipo.putIfAbsent(animatronico.getTipo(),
                                new Ocupacion(jugador.getId(), jugador.getNombre(),
                                        indiceJugador + 1, color));
                    }
                }
            }
            indiceJugador++;
        }
        boolean borradorAjustado = false;
        for (Map.Entry<TipoAnimatronico, Ocupacion> entrada : propietariosPorTipo.entrySet()) {
            if (!Objects.equals(entrada.getValue().idJugador(), idJugador)
                    && grupoBorrador.remove(entrada.getKey())) {
                borradorAjustado = true;
            }
        }
        if (borradorAjustado) {
            borradorModificado = !grupoBorrador.equals(grupoConfirmado);
            if (grupoEnviado != null) {
                borradorCambioDesdeEnvio = !grupoBorrador.equals(grupoEnviado);
            }
        }
        jugadores.repaint();
    }

    private record Ocupacion(String idJugador, String nombre, int numero, Color color) {
    }

    public void actualizar(RespuestaServidorDTO respuesta, String idJugador,
            boolean anfitrion, String error) {
        if (respuesta == null) {
            estado.setText(error == null ? "Conectate para ver el lobby." : error);
            return;
        }

        String rutaCampo = respuesta.getLobby() != null ? respuesta.getLobby().getUrlCampo() : null;
        java.net.URL recursoFondo = rutaCampo != null ? getClass().getResource(rutaCampo) : null;
        fondo = recursoFondo != null ? new javax.swing.ImageIcon(recursoFondo).getImage() : null;
        repaint();

        jugadoresModel.clear();
        List<JugadorLobbyDTO> miembros = respuesta.getLobby() != null
                ? respuesta.getLobby().getJugadores() : List.of();
        int cantidadEquipo = 0;
        Equipo equipoLocal = null;
        for (JugadorLobbyDTO jugador : miembros) {
            if (jugador == null) {
                continue;
            }
            AnimatronicoDTO[] grupo = jugador.getGrupo();
            jugadoresModel.addElement(jugador);
            if (Objects.equals(jugador.getId(), idJugador)) {
                equipoLocal = jugador.getEquipo();
                if (equipoLocal != null) {
                    for (JugadorLobbyDTO miembro : miembros) {
                        if (miembro != null && miembro.getEquipo() == equipoLocal) {
                            cantidadEquipo++;
                        }
                    }
                }
                sincronizarGrupo(grupo);
            }
        }
        actualizarOcupacion(miembros, idJugador);
        if (equipoLocal != null) {
            equipos.setSelectedItem(equipoLocal);
        }

        actualizarSolicitudes(respuesta.getSolicitudesPendientes(), anfitrion);
        iniciar.setEnabled(anfitrion && respuesta.getEstado() != null
                && respuesta.getEstado().isPuedeIniciar());
        JugadorLobbyDTO jugadorLocal = buscarLocal(miembros, idJugador);
        localListo = jugadorLocal != null && jugadorLocal.isListo();
        listo.setText(localListo ? "Quitar listo" : "Marcarme listo");
        listo.setEnabled(jugadorLocal != null);
        equipos.setEnabled(miembros.size() > 2 && jugadorLocal != null);
        actualizarBotonesTipo(jugadorLocal != null);
        if (equipoLocal != null) {
            limiteGrupo = cantidadEquipo == 1 ? 8 : 4;
            actualizarEstadoSeleccion("Jugadores: " + miembros.size() + "/4 | Tu equipo: "
                    + equipoLocal + " | Maximo de tu grupo: " + limiteGrupo);
        } else {
            limiteGrupo = 8;
            estado.setText("Solicitando unirse... esperando respuesta del anfitrion.");
        }
        actualizarEstadoGuardar();
        jugadores.repaint();
        iniciar.setEnabled(anfitrion && respuesta.getEstado() != null
                && respuesta.getEstado().isPuedeIniciar());
        if (error != null && !error.equals(ultimoMensajeError)) {
            ultimoMensajeError = error;
            JOptionPane.showMessageDialog(this, error, "Servidor", JOptionPane.WARNING_MESSAGE);
        } else if (error == null) {
            ultimoMensajeError = null;
        }
    }

    private void guardarGrupo() {
        if (grupoBorrador.size() > limiteGrupo) {
            estado.setText("Reduce tu grupo a " + limiteGrupo + " animatronicos antes de guardarlo.");
            return;
        }
        Set<TipoAnimatronico> grupoSolicitado = new LinkedHashSet<>(grupoBorrador);
        if (grupoSolicitado.equals(grupoConfirmado)) {
            borradorModificado = false;
            estado.setText("El grupo ya esta actualizado.");
            return;
        }
        grupoEnviado = grupoSolicitado;
        borradorCambioDesdeEnvio = false;
        borradorModificado = true;
        vista.seleccionarGrupo(new ArrayList<>(grupoBorrador));
        estado.setText("Grupo enviado. Esperando confirmacion del servidor...");
    }

    private void sincronizarGrupo(AnimatronicoDTO[] grupo) {
        Set<TipoAnimatronico> recibido = new LinkedHashSet<>();
        if (grupo != null) {
            for (AnimatronicoDTO animatronico : grupo) {
                if (animatronico != null && animatronico.getTipo() != null) {
                    recibido.add(animatronico.getTipo());
                }
            }
        }
        if (!grupoInicializado) {
            grupoInicializado = true;
            grupoConfirmado = recibido;
            grupoBorrador.clear();
            grupoBorrador.addAll(recibido);
            actualizarBotonesTipo();
            if (!grupoBorrador.isEmpty()) {
                vistaPrevia.mostrar(grupoBorrador.iterator().next());
            }
            return;
        }
        if (!recibido.equals(grupoConfirmado)) {
            grupoConfirmado = recibido;
            if (grupoEnviado != null && grupoEnviado.equals(recibido)) {
                if (!borradorCambioDesdeEnvio) {
                    grupoBorrador.clear();
                    grupoBorrador.addAll(recibido);
                }
                borradorModificado = !grupoBorrador.equals(recibido);
                grupoEnviado = null;
                borradorCambioDesdeEnvio = false;
            } else {
                if (!borradorModificado) {
                    grupoBorrador.clear();
                    grupoBorrador.addAll(recibido);
                }
            }
            actualizarBotonesTipo();
        } else if (grupoEnviado != null && grupoEnviado.equals(recibido)) {
            borradorModificado = !grupoBorrador.equals(recibido);
            grupoEnviado = null;
            borradorCambioDesdeEnvio = false;
        }
    }

    private void actualizarBotonesTipo() {
        actualizandoBotones = true;
        for (Map.Entry<TipoAnimatronico, JToggleButton> entrada : botonesTipos.entrySet()) {
            TipoAnimatronico tipo = entrada.getKey();
            JToggleButton boton = entrada.getValue();
            boolean seleccionado = grupoBorrador.contains(tipo);
            Ocupacion ocupacion = propietariosPorTipo.get(tipo);
            boolean propietarioAjeno = ocupacion != null
                    && !Objects.equals(ocupacion.idJugador(), idJugadorActual);
            boton.setEnabled(puedeEditarGrupo && !propietarioAjeno);
            boton.setSelected(seleccionado);
            Color fondo = seleccionado ? new Color(128, 92, 30)
                    : ocupacion == null ? Estilo.TARJETA
                            : mezclarConFondo(ocupacion.color());
            boton.setBackground(fondo);
            Color borde = ocupacion != null ? ocupacion.color()
                    : seleccionado ? Estilo.ORO : Estilo.BORDE;
            boton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(boton.isFocusOwner() ? Estilo.CREMA : borde,
                            boton.isFocusOwner() || ocupacion != null ? 3 : seleccionado ? 2 : 1),
                    BorderFactory.createEmptyBorder(4, 4, 4, 4)));
            if (ocupacion == null) {
                boton.setToolTipText(tipo.name() + " - libre");
            } else {
                boton.setToolTipText("Ocupado por " + ocupacion.nombre() + " - "
                        + PaletaJugadores.nombre(ocupacion.numero() - 1)
                        + " (jugador " + ocupacion.numero() + ")");
            }
        }
        actualizandoBotones = false;
    }

    private void actualizarBotonesTipo(boolean habilitados) {
        puedeEditarGrupo = habilitados;
        actualizarBotonesTipo();
    }

    private Color mezclarConFondo(Color color) {
        Color base = Estilo.PANEL;
        return new Color((base.getRed() * 3 + color.getRed()) / 4,
                (base.getGreen() * 3 + color.getGreen()) / 4,
                (base.getBlue() * 3 + color.getBlue()) / 4);
    }

    private void actualizarEstadoSeleccion() {
        actualizarEstadoSeleccion("");
    }

    private void actualizarEstadoSeleccion(String prefijo) {
        String detalle = " | Seleccionados: " + grupoBorrador.size() + "/" + limiteGrupo;
        if (grupoBorrador.size() > limiteGrupo) {
            detalle += " | Quita animatronicos para cumplir el limite";
        } else if (borradorModificado) {
            detalle += " | Cambios sin guardar";
        }
        estado.setText(prefijo + detalle);
        actualizarEstadoGuardar();
    }

    private void actualizarEstadoGuardar() {
        guardarGrupo.setEnabled(puedeEditarGrupo && grupoInicializado
                && grupoBorrador.size() <= limiteGrupo);
    }

    private JPanel crearSeccion(String titulo, Component contenido, Dimension dimension) {
        JPanel panel = Estilo.tarjeta(new BorderLayout(6, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 12, 12, 12));
        JLabel encabezado = new JLabel(titulo);
        encabezado.setForeground(Estilo.ORO);
        encabezado.setFont(Estilo.titulo(20));
        panel.add(encabezado, BorderLayout.NORTH);
        panel.setPreferredSize(dimension);
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    private void estilizarBoton(JButton boton, Color color) {
        Estilo.boton(boton, color);
    }

    private void actualizarSolicitudes(List<JugadorLobbyDTO> solicitudes, boolean anfitrion) {
        List<String> nuevasFirmas = new ArrayList<>();
        for (JugadorLobbyDTO solicitud : solicitudes) {
            if (solicitud != null) {
                nuevasFirmas.add(Objects.toString(solicitud.getId(), "") + '\0'
                        + Objects.toString(solicitud.getNombre(), ""));
            }
        }
        if (!nuevasFirmas.equals(firmasSolicitudes)) {
            firmasSolicitudes = nuevasFirmas;
            solicitudesActuales = solicitudes.stream().filter(Objects::nonNull).toList();
            paginaActualSolicitudes = 0;
            reconstruirPaginaSolicitudes();
        }
        anfitrionActual = anfitrion;
        for (JButton boton : botonesSolicitudes) {
            boton.setEnabled(anfitrion);
        }
        actualizarNavegacionSolicitudes();
        solicitudesContenedor.revalidate();
        solicitudesContenedor.repaint();
    }

    private void cambiarPaginaSolicitudes(int cambio) {
        int paginas = (solicitudesActuales.size() + SOLICITUDES_POR_PAGINA - 1)
                / SOLICITUDES_POR_PAGINA;
        int siguiente = paginaActualSolicitudes + cambio;
        if (siguiente >= 0 && siguiente < paginas) {
            paginaActualSolicitudes = siguiente;
            reconstruirPaginaSolicitudes();
            solicitudesContenedor.revalidate();
            solicitudesContenedor.repaint();
        }
    }

    private void reconstruirPaginaSolicitudes() {
        solicitudesContenedor.removeAll();
        botonesSolicitudes.clear();
        int inicio = paginaActualSolicitudes * SOLICITUDES_POR_PAGINA;
        int fin = Math.min(inicio + SOLICITUDES_POR_PAGINA, solicitudesActuales.size());
        if (inicio == fin) {
            JLabel vacio = new JLabel("No hay solicitudes pendientes.", SwingConstants.CENTER);
            vacio.setForeground(new Color(190, 201, 214));
            solicitudesContenedor.add(vacio);
        } else {
            for (int i = inicio; i < fin; i++) {
                solicitudesContenedor.add(crearFilaSolicitud(solicitudesActuales.get(i)));
            }
        }
        actualizarNavegacionSolicitudes();
    }

    private void actualizarNavegacionSolicitudes() {
        int paginas = (solicitudesActuales.size() + SOLICITUDES_POR_PAGINA - 1)
                / SOLICITUDES_POR_PAGINA;
        paginaSolicitudes.setText(paginas == 0 ? "0 / 0"
                : (paginaActualSolicitudes + 1) + " / " + paginas);
        solicitudesAnterior.getParent().setVisible(paginas > 1);
        solicitudesAnterior.setEnabled(anfitrionActual && paginaActualSolicitudes > 0);
        solicitudesSiguiente.setEnabled(
                anfitrionActual && paginaActualSolicitudes + 1 < paginas);
    }

    private JPanel crearFilaSolicitud(JugadorLobbyDTO solicitud) {
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setBackground(Estilo.TARJETA);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE, 2),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, Estilo.ORO),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10))));

        JLabel nombre = new JLabel();
        nombre.putClientProperty("html.disable", Boolean.TRUE);
        nombre.setText(solicitud.getNombre());
        nombre.setForeground(Estilo.CREMA);
        nombre.setFont(Estilo.texto(Font.BOLD, 14));
        nombre.setIconTextGap(12);
        byte[] avatar = solicitud.getAvatar();
        if (avatar != null && avatar.length > 0) {
            nombre.setIcon(new ImageIcon(new ImageIcon(avatar).getImage()
                    .getScaledInstance(44, 44, Image.SCALE_SMOOTH)));
        }

        JPanel acciones = new JPanel(new GridBagLayout());
        acciones.setOpaque(false);
        JButton aceptar = new JButton("Aceptar");
        JButton rechazar = new JButton("Rechazar");
        estilizarBoton(aceptar, Estilo.VERDE);
        estilizarBoton(rechazar, Estilo.ROJO);
        aceptar.setFont(Estilo.texto(Font.BOLD, 12));
        rechazar.setFont(Estilo.texto(Font.BOLD, 12));
        aceptar.addActionListener(e -> vista.resolverSolicitudUnion(solicitud.getId(), true));
        rechazar.addActionListener(e -> vista.resolverSolicitudUnion(solicitud.getId(), false));
        botonesSolicitudes.add(aceptar);
        botonesSolicitudes.add(rechazar);
        acciones.add(aceptar);
        GridBagConstraints separacion = new GridBagConstraints();
        separacion.insets = new Insets(0, 8, 0, 0);
        acciones.add(rechazar, separacion);

        fila.add(nombre, BorderLayout.CENTER);
        fila.add(acciones, BorderLayout.EAST);
        fila.setPreferredSize(new Dimension(0, 68));
        return fila;
    }

    private static JugadorLobbyDTO buscarLocal(List<JugadorLobbyDTO> jugadores, String id) {
        for (JugadorLobbyDTO jugador : jugadores) {
            if (jugador != null && Objects.equals(jugador.getId(), id)) {
                return jugador;
            }
        }
        return null;
    }

    private ListCellRenderer<? super JugadorLobbyDTO> crearRenderizadorJugador() {
        return (lista, jugador, indice, seleccionado, foco) -> {
            String seguro = Objects.toString(jugador.getNombre(), "")
                    .replace("&", "&amp;").replace("<", "&lt;");
            String detalle = "<html><b style='font-size:13px'>" + seguro
                    + (jugador.isListo() ? " &nbsp;<font color='#5CE0A0'>✔ Listo</font>" : "")
                    + "</b><br>Jugador " + (indice + 1) + " (" + PaletaJugadores.nombre(indice)
                    + "), equipo " + jugador.getEquipo() + ", "
                    + (jugador.getGrupo() == null ? 0 : jugador.getGrupo().length)
                    + " animatrónicos</html>";
            JLabel etiqueta = new JLabel(detalle);
            etiqueta.setIconTextGap(12);
            etiqueta.setOpaque(true);
            Color colorJugador = coloresPorJugador.getOrDefault(jugador.getId(),
                    new Color(170, 182, 198));
            etiqueta.setForeground(colorJugador);
            etiqueta.setBackground(seleccionado ? new Color(40, 100, 145) : Estilo.TARJETA);
            etiqueta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 5, 0, 0, colorJugador),
                    BorderFactory.createEmptyBorder(6, 6, 6, 6)));
            byte[] avatar = jugador.getAvatar();
            if (avatar != null && avatar.length > 0) {
                etiqueta.setIcon(new javax.swing.ImageIcon(
                        new javax.swing.ImageIcon(avatar).getImage()
                                .getScaledInstance(46, 46, java.awt.Image.SCALE_SMOOTH)));
            }
            return etiqueta;
        };
    }

        private final class VistaPreviaAnimatronico extends JPanel {
            private final JLabel nombre = new JLabel("", SwingConstants.CENTER);
            private final JLabel estadisticas = new JLabel("", SwingConstants.CENTER);
            private final JPanel habilidades = new JPanel();
            private AnimatronicoSprite sprite;
            private final JPanel escena = new JPanel() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    super.paintComponent(graphics);
                    if (sprite == null) {
                        return;
                    }
                    Graphics2D g = (Graphics2D) graphics.create();
                    double escala = Math.min(getWidth() / 250.0, getHeight() / 300.0);
                    int anchoEscena = (int) (250 * escala);
                    int altoEscena = (int) (300 * escala);
                    g.translate((getWidth() - anchoEscena) / 2, (getHeight() - altoEscena) / 2);
                    g.scale(escala, escala);
                    sprite.setBounds(0, 0);
                    sprite.dibujar(g, null);
                    g.dispose();
                }
            };
            private final Timer animacion = new Timer(16, e -> {
                if (sprite != null) {
                    if (sprite.actualizar(System.nanoTime())) {
                        escena.repaint();
                    }
                }
            });

            private VistaPreviaAnimatronico() {
                setLayout(new BorderLayout(6, 8));
                setBackground(Estilo.PANEL);
                setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                setPreferredSize(new Dimension(280, 500));
                nombre.setForeground(Color.WHITE);
                nombre.setFont(nombre.getFont().deriveFont(Font.BOLD, 17f));
                estadisticas.setForeground(Estilo.ORO);
                escena.setOpaque(true);
                escena.setBackground(Estilo.NOCHE);
                escena.setPreferredSize(new Dimension(260, 190));
                habilidades.setLayout(new BoxLayout(habilidades, BoxLayout.Y_AXIS));
                habilidades.setOpaque(false);
                JPanel datos = new JPanel(new BorderLayout(4, 8));
                datos.setOpaque(false);
                datos.add(nombre, BorderLayout.NORTH);
                datos.add(estadisticas, BorderLayout.CENTER);
                datos.add(escena, BorderLayout.SOUTH);
                add(datos, BorderLayout.NORTH);
                JPanel listaHabilidades = new JPanel(new BorderLayout(4, 5));
                listaHabilidades.setOpaque(false);
                JLabel titulo = new JLabel("Habilidades");
                titulo.setForeground(Color.WHITE);
                titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 14f));
                listaHabilidades.add(titulo, BorderLayout.NORTH);
                listaHabilidades.add(habilidades, BorderLayout.CENTER);
                add(listaHabilidades, BorderLayout.CENTER);
                addHierarchyListener(event -> {
                    if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                        if (isShowing()) {
                            if (sprite != null) {
                                sprite.sincronizarReloj(System.nanoTime());
                            }
                            animacion.start();
                        } else {
                            animacion.stop();
                            if (sprite != null) {
                                sprite.sincronizarReloj(System.nanoTime());
                            }
                        }
                    }
                });
            }

            private void mostrar(TipoAnimatronico tipo) {
                if (tipo == null) {
                    return;
                }
                nombre.setText(tipo.name());
                estadisticas.setText("VIDA " + tipo.getVidaBase() + "   |   FUERZA "
                        + tipo.getFuerzaBase());
                sprite = new AnimatronicoSprite("vista-previa", tipo.name());
                habilidades.removeAll();
                for (HabilidadDTO habilidad : tipo.getHabilidades()) {
                    if (habilidad != null) {
                        habilidades.add(crearTarjetaHabilidad(habilidad));
                    }
                }
                habilidades.revalidate();
                habilidades.repaint();
                escena.repaint();
            }

            private JPanel crearTarjetaHabilidad(HabilidadDTO habilidad) {
                JPanel tarjeta = new JPanel(new BorderLayout(4, 3));
                tarjeta.setOpaque(true);
                tarjeta.setBackground(Estilo.TARJETA);
                tarjeta.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Estilo.BORDE),
                        BorderFactory.createEmptyBorder(7, 8, 7, 8)));
                String nombreHabilidad = habilidad.getTipo() == null
                        ? "Habilidad" : habilidad.getTipo().name();
                JLabel titulo = new JLabel(nombreHabilidad + "  |  Poder: " + habilidad.getPoder());
                titulo.setForeground(Estilo.ORO);
                titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 12f));
                tarjeta.add(titulo, BorderLayout.NORTH);
                JTextArea descripcion = new JTextArea(
                        Objects.toString(habilidad.getDescripcion(), "Sin descripcion disponible."));
                descripcion.setLineWrap(true);
                descripcion.setWrapStyleWord(true);
                descripcion.setEditable(false);
                descripcion.setFocusable(false);
                descripcion.setOpaque(false);
                descripcion.setForeground(Color.WHITE);
                descripcion.setFont(descripcion.getFont().deriveFont(11f));
                descripcion.setRows(3);
                tarjeta.add(descripcion, BorderLayout.CENTER);
                tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
                tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
                return tarjeta;
            }
        }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Estilo.NOCHE);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (fondo != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
            g2.setColor(new Color(18, 12, 30, 140));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

}