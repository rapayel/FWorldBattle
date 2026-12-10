package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import org.dtos.AnimatronicoDTO;
import org.dtos.HabilidadDTO;
import org.dtos.JugadorDTO;
import org.dtos.RespuestaServidorDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.enums.Equipo;
import org.enums.TipoHabilidad;
import org.presentacion.mvc.VistaJuego;

public final class PanelBatalla extends JPanel {
    private final VistaJuego vista;
    private final JTextArea estadoBatalla = new JTextArea();
    private final JPanel acciones = new JPanel(new GridLayout(0, 1, 5, 5));
    private final JComboBox<AnimatronicoDTO> animatronicos = new JComboBox<>();
    private final JLabel turno = new JLabel("Esperando datos de batalla...");
    private final PanelCampoBatalla campoBatalla = new PanelCampoBatalla();
    private String ultimoMensajeError;
    private Equipo ganadorMostrado;

    public PanelBatalla(VistaJuego vista) {
        this.vista = vista;
        setOpaque(false);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        estadoBatalla.setEditable(false);
        estadoBatalla.setBackground(new Color(20, 26, 36));
        estadoBatalla.setForeground(Color.WHITE);
        acciones.setOpaque(false);
        JPanel lateral = new JPanel(new BorderLayout(8, 8));
        lateral.setOpaque(false);
        lateral.add(turno, BorderLayout.NORTH);
        JPanel controles = new JPanel(new BorderLayout(5, 5));
        controles.setOpaque(false);
        controles.add(animatronicos, BorderLayout.NORTH);
        controles.add(acciones, BorderLayout.CENTER);
        lateral.add(new JScrollPane(estadoBatalla), BorderLayout.CENTER);
        lateral.add(controles, BorderLayout.SOUTH);
        lateral.setPreferredSize(new java.awt.Dimension(300, 400));
        campoBatalla.setPreferredSize(new java.awt.Dimension(850, 620));
        add(campoBatalla, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);
        animatronicos.setRenderer(crearRenderizadorAnimatronico());
    }

    public void actualizar(RespuestaServidorDTO respuesta, String idJugador, String error) {
        ResultadoAtaqueDTO resultado = respuesta != null ? respuesta.getResultadoAtaque() : null;
        String rutaCampo = respuesta != null && respuesta.getLobby() != null
                ? respuesta.getLobby().getUrlCampo() : null;
        List<JugadorDTO> jugadores = resultado != null && resultado.getJugadores() != null
                ? resultado.getJugadores()
                : respuesta != null && respuesta.getEstado() != null
                        ? respuesta.getEstado().getJugadores() : List.of();
        campoBatalla.actualizar(jugadores, rutaCampo, resultado);

        StringBuilder texto = new StringBuilder();
        animatronicos.removeAllItems();
        List<HabilidadDTO> habilidadesDisponibles = new ArrayList<>();
        boolean esMiTurno = false;
        for (JugadorDTO jugador : jugadores) {
            if (jugador == null) {
                continue;
            }
            texto.append(jugador.getEquipo()).append(" | ").append(jugador.getNombre())
                    .append(jugador.getId().equals(idJugador) ? " (TU)" : "")
                    .append('\n');
            AnimatronicoDTO[] grupo = jugador.getGrupo();
            if (grupo == null) {
                continue;
            }
            for (AnimatronicoDTO animatronico : grupo) {
                if (animatronico == null) {
                    continue;
                }
                texto.append("  ").append(animatronico.getTipo())
                        .append("  HP ").append(animatronico.getVidaActual())
                        .append('/').append(animatronico.getVidaTotal())
                        .append(animatronico.isVivo() ? "" : "  KO").append('\n');
                if (jugador.getId().equals(idJugador) && animatronico.isVivo()) {
                    animatronicos.addItem(animatronico);
                    if (resultado != null && idJugador.equals(resultado.getIdJugadorTurnoActual())
                            && animatronico.isTurnoAnimatronico()) {
                        esMiTurno = true;
                        animatronicos.setSelectedItem(animatronico);
                        if (animatronico.getHabilidades() != null) {
                            habilidadesDisponibles.addAll(List.of(animatronico.getHabilidades()));
                        }
                    }
                }
            }
        }
        estadoBatalla.setText(texto.toString());
        turno.setText(resultado != null && resultado.getIdJugadorTurnoActual() != null
                ? "Turno de: " + resultado.getIdJugadorTurnoActual()
                : "Partida iniciada");
        actualizarAcciones(habilidadesDisponibles, esMiTurno);

        if (resultado != null && resultado.getEquipoGanador() != null
                && resultado.getEquipoGanador() != ganadorMostrado) {
            ganadorMostrado = resultado.getEquipoGanador();
            JOptionPane.showMessageDialog(this, "Gana " + resultado.getEquipoGanador() + "!");
        }
        if (error != null && !error.equals(ultimoMensajeError)) {
            ultimoMensajeError = error;
            JOptionPane.showMessageDialog(this, error, "Servidor", JOptionPane.WARNING_MESSAGE);
        } else if (error == null) {
            ultimoMensajeError = null;
        }
    }

    private void actualizarAcciones(List<HabilidadDTO> habilidades, boolean esMiTurno) {
        acciones.removeAll();
        for (HabilidadDTO habilidad : habilidades) {
            if (habilidad == null || habilidad.getTipo() == null) {
                continue;
            }
            JButton boton = new JButton(habilidad.getTipo().name());
            boton.setEnabled(esMiTurno);
            boton.setToolTipText(habilidad.getDescripcion());
            boton.addActionListener(e -> atacar(habilidad.getTipo()));
            acciones.add(boton);
        }
        if (habilidades.isEmpty()) {
            acciones.add(new JLabel(esMiTurno ? "No hay habilidades disponibles." : "Esperando tu turno."));
        }
        acciones.revalidate();
        acciones.repaint();
    }

    private void atacar(TipoHabilidad habilidad) {
        AnimatronicoDTO seleccionado = (AnimatronicoDTO) animatronicos.getSelectedItem();
        if (seleccionado != null) {
            vista.atacar(seleccionado.getIdAnimatronico(), habilidad);
        }
    }

    private ListCellRenderer<? super AnimatronicoDTO> crearRenderizadorAnimatronico() {
        return (lista, animatronico, indice, seleccionado, foco) -> {
            JLabel etiqueta = new JLabel(animatronico == null ? "" : animatronico.getTipo().name());
            etiqueta.setOpaque(true);
            etiqueta.setBackground(seleccionado ? new Color(40, 100, 145) : Color.WHITE);
            if (animatronico != null && animatronico.getTipo() != null) {
                String ruta = "/animatronicos/" + animatronico.getTipo().name() + ".png";
                java.net.URL recurso = getClass().getResource(ruta);
                if (recurso != null) {
                    etiqueta.setIcon(new javax.swing.ImageIcon(
                            new javax.swing.ImageIcon(recurso).getImage()
                                    .getScaledInstance(56, 56, java.awt.Image.SCALE_SMOOTH)));
                }
            }
            return etiqueta;
        };
    }

}
