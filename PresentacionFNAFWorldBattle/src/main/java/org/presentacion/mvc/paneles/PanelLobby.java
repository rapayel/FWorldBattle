package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import org.dtos.AnimatronicoDTO;
import org.dtos.JugadorLobbyDTO;
import org.dtos.RespuestaServidorDTO;
import org.enums.Equipo;
import org.enums.TipoAnimatronico;
import org.presentacion.mvc.VistaJuego;

public final class PanelLobby extends JPanel {
    private final VistaJuego vista;
    private final DefaultListModel<TipoAnimatronico> tiposModel = new DefaultListModel<>();
    private final JList<TipoAnimatronico> tipos = new JList<>(tiposModel);
    private final DefaultListModel<JugadorLobbyDTO> jugadoresModel = new DefaultListModel<>();
    private final JList<JugadorLobbyDTO> jugadores = new JList<>(jugadoresModel);
    private final JPanel solicitudesContenedor = new JPanel();
    private final List<JButton> botonesSolicitudes = new ArrayList<>();
    private final JComboBox<Equipo> equipos = new JComboBox<>(Equipo.values());
    private final JLabel estado = new JLabel("Esperando actualizacion...");
    private final JButton listo = new JButton("Marcarme listo");
    private final JButton iniciar = new JButton("Iniciar partida");
    private String ultimoMensajeError;
    private boolean localListo;
    private boolean actualizandoSeleccion;
    private int limiteGrupo = 8;
    private Image fondo;
    private List<String> firmasSolicitudes = List.of();

    public PanelLobby(VistaJuego vista) {
        this.vista = vista;
        setOpaque(false);
        for (TipoAnimatronico tipo : TipoAnimatronico.values()) {
            tiposModel.addElement(tipo);
        }
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(17, 22, 32));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel contenido = new JPanel(new GridLayout(1, 3, 12, 0));
        contenido.setOpaque(false);
        jugadores.setCellRenderer(crearRenderizadorJugador());
        contenido.add(crearSeccion("Jugadores", new JScrollPane(jugadores)));
        tipos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tipos.setVisibleRowCount(16);
        tipos.setCellRenderer(crearRenderizadorTipo());
        tipos.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting() && !actualizandoSeleccion
                    && tipos.getSelectedIndices().length > limiteGrupo) {
                actualizandoSeleccion = true;
                int[] seleccionados = tipos.getSelectedIndices();
                tipos.removeSelectionInterval(seleccionados[seleccionados.length - 1],
                        seleccionados[seleccionados.length - 1]);
                actualizandoSeleccion = false;
                estado.setText("Tu equipo permite hasta " + limiteGrupo + " animatronicos.");
            }
        });
        contenido.add(crearSeccion("Elige hasta ocho animatronicos", new JScrollPane(tipos)));
        solicitudesContenedor.setLayout(new BoxLayout(solicitudesContenedor, BoxLayout.Y_AXIS));
        solicitudesContenedor.setBackground(new Color(27, 35, 48));
        contenido.add(crearSeccion("Solicitudes pendientes", new JScrollPane(solicitudesContenedor)));
        add(contenido, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 8));
        pie.setOpaque(false);
        estado.setForeground(Color.WHITE);
        pie.add(estado, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.setOpaque(false);
        JButton cambiarEquipo = new JButton("Cambiar equipo");
        JButton guardarGrupo = new JButton("Guardar grupo");
        JButton actualizar = new JButton("Actualizar");
        acciones.add(equipos);
        acciones.add(cambiarEquipo);
        acciones.add(guardarGrupo);
        acciones.add(listo);
        acciones.add(iniciar);
        acciones.add(actualizar);
        pie.add(acciones, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);

        cambiarEquipo.addActionListener(e -> vista.seleccionarEquipo((Equipo) equipos.getSelectedItem()));
        guardarGrupo.addActionListener(e -> vista.seleccionarGrupo(tipos.getSelectedValuesList()));
        listo.addActionListener(e -> vista.marcarListo(!localListo));
        iniciar.addActionListener(e -> vista.iniciarPartida());
        actualizar.addActionListener(e -> vista.consultarLobby());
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
                seleccionarTipos(grupo);
            }
        }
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
        if (equipoLocal != null) {
            limiteGrupo = cantidadEquipo == 1 ? 8 : 4;
            int seleccionados = tipos.getSelectedIndices().length;
            if (seleccionados > limiteGrupo) {
                tipos.clearSelection();
            }
            estado.setText("Jugadores: " + miembros.size() + "/4 | Tu equipo: " + equipoLocal
                    + " | Maximo de tu grupo: " + limiteGrupo);
        } else {
            limiteGrupo = 8;
            estado.setText("Solicitando unirse... esperando respuesta del anfitrion.");
        }
        iniciar.setEnabled(anfitrion && respuesta.getEstado() != null
                && respuesta.getEstado().isPuedeIniciar());
        if (error != null && !error.equals(ultimoMensajeError)) {
            ultimoMensajeError = error;
            JOptionPane.showMessageDialog(this, error, "Servidor", JOptionPane.WARNING_MESSAGE);
        } else if (error == null) {
            ultimoMensajeError = null;
        }
    }

    private JPanel crearSeccion(String titulo, JScrollPane contenido) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(new Color(27, 35, 48));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(30, 160, 220)),
                titulo));
        panel.setPreferredSize(new Dimension(300, 450));
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    private void seleccionarTipos(AnimatronicoDTO[] grupo) {
        if (grupo == null) {
            tipos.clearSelection();
            return;
        }
        List<Integer> indices = new ArrayList<>();
        for (AnimatronicoDTO animatronico : grupo) {
            if (animatronico == null || animatronico.getTipo() == null) {
                continue;
            }
            int index = animatronico.getTipo().ordinal();
            if (index >= 0 && index < tiposModel.size()) {
                indices.add(index);
            }
        }
        tipos.setSelectedIndices(indices.stream().mapToInt(Integer::intValue).toArray());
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
            solicitudesContenedor.removeAll();
            botonesSolicitudes.clear();
            if (solicitudes.isEmpty()) {
                solicitudesContenedor.add(new JLabel("Sin solicitudes pendientes."));
            } else {
                for (JugadorLobbyDTO solicitud : solicitudes) {
                    if (solicitud != null) {
                        solicitudesContenedor.add(crearFilaSolicitud(solicitud));
                    }
                }
            }
        }
        for (JButton boton : botonesSolicitudes) {
            boton.setEnabled(anfitrion);
        }
        solicitudesContenedor.revalidate();
        solicitudesContenedor.repaint();
    }

    private JPanel crearFilaSolicitud(JugadorLobbyDTO solicitud) {
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        JLabel nombre = new JLabel(solicitud.getNombre());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        acciones.setOpaque(false);
        JButton aceptar = new JButton("Aceptar");
        JButton rechazar = new JButton("Rechazar");
        aceptar.addActionListener(e -> vista.resolverSolicitudUnion(solicitud.getId(), true));
        rechazar.addActionListener(e -> vista.resolverSolicitudUnion(solicitud.getId(), false));
        botonesSolicitudes.add(aceptar);
        botonesSolicitudes.add(rechazar);
        acciones.add(aceptar);
        acciones.add(rechazar);
        fila.add(nombre, BorderLayout.CENTER);
        fila.add(acciones, BorderLayout.EAST);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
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

    private ListCellRenderer<? super TipoAnimatronico> crearRenderizadorTipo() {
        return (lista, tipo, indice, seleccionado, foco) -> {
            JLabel etiqueta = new JLabel(tipo.name());
            etiqueta.setOpaque(true);
            etiqueta.setBackground(seleccionado ? new Color(40, 100, 145) : Color.WHITE);
            String nombreIcono = tipo.name().toLowerCase(java.util.Locale.ROOT) + "_ico.png";
            java.net.URL recurso = getClass().getResource("/iconos/" + nombreIcono);
            if (recurso == null) {
                recurso = getClass().getResource("/iconos/" + tipo.name() + "_ico.png");
            }

            if (recurso != null) {
                etiqueta.setIcon(new javax.swing.ImageIcon(
                        new javax.swing.ImageIcon(recurso).getImage()
                                .getScaledInstance(36, 36, java.awt.Image.SCALE_SMOOTH)));
            }
            return etiqueta;
        };
    }

    private ListCellRenderer<? super JugadorLobbyDTO> crearRenderizadorJugador() {
        return (lista, jugador, indice, seleccionado, foco) -> {
            String detalle = jugador.getNombre() + " | " + jugador.getEquipo()
                    + " | " + (jugador.getGrupo() == null ? 0 : jugador.getGrupo().length)
                    + " animatronicos" + (jugador.isListo() ? " | LISTO" : "");
            JLabel etiqueta = new JLabel(detalle);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(seleccionado ? new Color(40, 100, 145) : Color.WHITE);
            byte[] avatar = jugador.getAvatar();
            if (avatar != null && avatar.length > 0) {
                etiqueta.setIcon(new javax.swing.ImageIcon(
                        new javax.swing.ImageIcon(avatar).getImage()
                                .getScaledInstance(46, 46, java.awt.Image.SCALE_SMOOTH)));
            }
            return etiqueta;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (fondo != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
            g2.setColor(new Color(8, 12, 20, 130));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

}
