package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
    private final JPanel estadoJugadores = new JPanel();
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
        estadoJugadores.setLayout(new BoxLayout(estadoJugadores, BoxLayout.Y_AXIS));
        estadoJugadores.setOpaque(false);
        acciones.setOpaque(false);
        JPanel lateral = new JPanel(new BorderLayout(8, 8));
        lateral.setOpaque(false);
        turno.setForeground(Color.WHITE);
        turno.setFont(turno.getFont().deriveFont(Font.BOLD, 15f));
        lateral.add(turno, BorderLayout.NORTH);
        JPanel controles = new JPanel(new BorderLayout(5, 5));
        controles.setOpaque(false);
        controles.add(animatronicos, BorderLayout.NORTH);
        controles.add(acciones, BorderLayout.CENTER);
        lateral.add(estadoJugadores, BorderLayout.CENTER);
        lateral.add(controles, BorderLayout.SOUTH);
        lateral.setPreferredSize(new Dimension(300, 580));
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

        estadoJugadores.removeAll();
        animatronicos.removeAllItems();
        List<HabilidadDTO> habilidadesDisponibles = new ArrayList<>();
        List<AnimatronicoDTO> grupoLocalVivo = new ArrayList<>();
        String idJugadorTurno = resultado != null ? resultado.getIdJugadorTurnoActual() : null;
        if (idJugadorTurno == null) {
            for (JugadorDTO jugador : jugadores) {
                if (jugador != null && jugador.isMiTurno()) {
                    idJugadorTurno = jugador.getId();
                    break;
                }
            }
        }
        JugadorDTO jugadorTurno = null;
        AnimatronicoDTO animatronicoTurno = null;
        boolean esMiTurno = false;
        int indiceJugador = 0;
        for (JugadorDTO jugador : jugadores) {
            if (jugador == null) {
                continue;
            }
            estadoJugadores.add(crearTarjetaJugador(jugador, indiceJugador));
            if (Objects.equals(jugador.getId(), idJugadorTurno)) {
                jugadorTurno = jugador;
            }
            boolean esJugadorLocal = Objects.equals(jugador.getId(), idJugador);
            AnimatronicoDTO[] grupo = jugador.getGrupo();
            if (grupo != null) {
                for (AnimatronicoDTO animatronico : grupo) {
                    if (animatronico == null) {
                        continue;
                    }
                    if (esJugadorLocal && animatronico.isVivo()) {
                        grupoLocalVivo.add(animatronico);
                    }
                    if (Objects.equals(jugador.getId(), idJugadorTurno)
                            && animatronico.isTurnoAnimatronico()) {
                        animatronicoTurno = animatronico;
                        if (esJugadorLocal && animatronico.isVivo()) {
                            esMiTurno = true;
                            if (animatronico.getHabilidades() != null) {
                                habilidadesDisponibles.addAll(List.of(animatronico.getHabilidades()));
                            }
                        }
                    }
                }
            }
            indiceJugador++;
        }
        if (esMiTurno && animatronicoTurno != null) {
            animatronicos.addItem(animatronicoTurno);
            animatronicos.setSelectedItem(animatronicoTurno);
        } else {
            for (AnimatronicoDTO animatronico : grupoLocalVivo) {
                animatronicos.addItem(animatronico);
            }
        }
        animatronicos.setEnabled(esMiTurno && animatronicoTurno != null);
        estadoJugadores.revalidate();
        estadoJugadores.repaint();
        if (resultado != null && resultado.getEquipoGanador() != null) {
            turno.setText("Partida finalizada - gana " + resultado.getEquipoGanador());
            turno.setForeground(new Color(255, 218, 90));
            esMiTurno = false;
        } else if (jugadorTurno != null) {
            String prefijo = Objects.equals(jugadorTurno.getId(), idJugador)
                    ? "Tu turno" : "Turno de " + jugadorTurno.getNombre();
            turno.setText(prefijo + (animatronicoTurno != null
                    ? " - " + animatronicoTurno.getTipo() : ""));
            turno.setForeground(PaletaJugadores.color(jugadores.indexOf(jugadorTurno)));
        } else {
            turno.setText("Esperando el siguiente turno...");
            turno.setForeground(Color.WHITE);
        }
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

    private JPanel crearTarjetaJugador(JugadorDTO jugador, int indiceJugador) {
        Color colorJugador = PaletaJugadores.color(indiceJugador);
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(new Color(24, 31, 43));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorJugador, 2),
                BorderFactory.createEmptyBorder(5, 7, 5, 7)));
        JLabel nombre = new JLabel("JUGADOR " + (indiceJugador + 1) + " ("
                + PaletaJugadores.nombre(indiceJugador).toUpperCase(java.util.Locale.ROOT)
                + ")  |  " + jugador.getNombre() + "  |  " + jugador.getEquipo()
                + (jugador.isMiTurno() ? "  |  JUGANDO" : ""));
        nombre.setForeground(colorJugador);
        nombre.setFont(nombre.getFont().deriveFont(Font.BOLD, 12f));
        nombre.setAlignmentX(LEFT_ALIGNMENT);
        tarjeta.add(nombre);
        AnimatronicoDTO[] grupo = jugador.getGrupo();
        if (grupo != null) {
            for (AnimatronicoDTO animatronico : grupo) {
                if (animatronico == null) {
                    continue;
                }
                String texto = Objects.toString(animatronico.getTipo(), "Animatronico")
                        + "   " + animatronico.getVidaActual() + "/" + animatronico.getVidaTotal()
                        + (animatronico.isVivo() ? "" : "  KO");
                JLabel detalle = new JLabel(texto);
                detalle.setForeground(animatronico.isVivo()
                        ? new Color(220, 228, 238) : new Color(150, 155, 165));
                detalle.setFont(detalle.getFont().deriveFont(10.5f));
                detalle.setAlignmentX(LEFT_ALIGNMENT);
                detalle.setToolTipText("Fuerza " + animatronico.getFuerza()
                        + " | Armadura " + animatronico.getArmadura());
                tarjeta.add(detalle);
            }
        }
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);
        return tarjeta;
    }

    private void actualizarAcciones(List<HabilidadDTO> habilidades, boolean esMiTurno) {
        acciones.removeAll();
        for (HabilidadDTO habilidad : habilidades) {
            if (habilidad == null || habilidad.getTipo() == null) {
                continue;
            }
            JButton boton = new JButton(habilidad.getTipo().name());
            boton.setForeground(Color.WHITE);
            boton.setBackground(new Color(28, 111, 169));
            boton.setFocusPainted(false);
            boton.setEnabled(esMiTurno);
            boton.setToolTipText(habilidad.getDescripcion());
            boton.addActionListener(e -> atacar(habilidad.getTipo()));
            acciones.add(boton);
        }
        if (habilidades.isEmpty()) {
            JLabel sinHabilidades = new JLabel(
                    esMiTurno ? "No hay habilidades disponibles." : "Esperando tu turno.");
            sinHabilidades.setForeground(new Color(207, 217, 229));
            acciones.add(sinHabilidades);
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
            etiqueta.setForeground(seleccionado ? Color.WHITE : new Color(230, 235, 242));
            etiqueta.setBackground(seleccionado ? new Color(40, 100, 145) : new Color(37, 47, 63));
            if (animatronico != null && animatronico.getTipo() != null) {
                String nombreSprite = AnimatronicoSprite.normalizarNombreSprite(
                        animatronico.getTipo().name());
                String ruta = "/animatronicos/" + nombreSprite + ".png";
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
