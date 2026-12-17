package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import org.dtos.AnimatronicoDTO;
import org.dtos.HabilidadDTO;
import org.dtos.JugadorDTO;
import org.dtos.RespuestaServidorDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.enums.Equipo;
import org.enums.TipoHabilidad;
import org.presentacion.mvc.VistaJuego;

/**
 * 
 * @author lagar
 */
public final class PanelBatalla extends JPanel {
    private final VistaJuego vista;
    private final JPanel jugadoresEquipo1 = new JPanel();
    private final JPanel jugadoresEquipo2 = new JPanel();
    private final JPanel panelEquipo1 = new JPanel(new BorderLayout(6, 6));
    private final JPanel panelEquipo2 = new JPanel(new BorderLayout(6, 6));
    private final JPanel acciones = new JPanel(new GridLayout(1, 3, 10, 0));
    private final JPanel tarjetaAnimatronicoTurno = new JPanel(new BorderLayout(10, 0));
    private final JLabel iconoAnimatronicoTurno = new JLabel();
    private final JLabel nombreAnimatronicoTurno = new JLabel("Esperando turno...");
    private final JLabel turno = new JLabel("Esperando datos de batalla...");
    private final javax.swing.JTextArea descripcionHabilidad = new javax.swing.JTextArea(
            "Pasa el cursor sobre una habilidad para consultar sus detalles.");
    private final PanelCampoBatalla campoBatalla = new PanelCampoBatalla();
    private String ultimoMensajeError;
    private AnimatronicoDTO animatronicoAtacante;

    public PanelBatalla(VistaJuego vista) {
        this.vista = vista;
        setOpaque(true);
        setBackground(Estilo.NOCHE);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        configurarPanelEquipo(panelEquipo1, jugadoresEquipo1, "Equipo 1");
        configurarPanelEquipo(panelEquipo2, jugadoresEquipo2, "Equipo 2");
        acciones.setOpaque(false);
        tarjetaAnimatronicoTurno.setOpaque(true);
        tarjetaAnimatronicoTurno.setBackground(Estilo.TARJETA);
        tarjetaAnimatronicoTurno.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(2, 8, 2, 10)));
        iconoAnimatronicoTurno.setHorizontalAlignment(JLabel.CENTER);
        iconoAnimatronicoTurno.setPreferredSize(new Dimension(40, 40));
        nombreAnimatronicoTurno.setForeground(new Color(230, 235, 242));
        nombreAnimatronicoTurno.setFont(
                nombreAnimatronicoTurno.getFont().deriveFont(Font.BOLD, 13f));
        tarjetaAnimatronicoTurno.add(iconoAnimatronicoTurno, BorderLayout.WEST);
        tarjetaAnimatronicoTurno.add(nombreAnimatronicoTurno, BorderLayout.CENTER);
        turno.setForeground(Estilo.ORO);
        turno.setFont(Estilo.titulo(24));
        descripcionHabilidad.setEditable(false);
        descripcionHabilidad.setFocusable(false);
        descripcionHabilidad.setLineWrap(true);
        descripcionHabilidad.setWrapStyleWord(true);
        descripcionHabilidad.setOpaque(false);
        descripcionHabilidad.setForeground(new Color(207, 217, 229));
        descripcionHabilidad.setFont(descripcionHabilidad.getFont().deriveFont(12f));

        JPanel actorYAcciones = new JPanel(new BorderLayout(8, 8));
        actorYAcciones.setOpaque(false);
        actorYAcciones.setPreferredSize(new Dimension(560, 108));
        tarjetaAnimatronicoTurno.setPreferredSize(new Dimension(560, 44));
        actorYAcciones.add(tarjetaAnimatronicoTurno, BorderLayout.NORTH);
        actorYAcciones.add(acciones, BorderLayout.CENTER);

        JPanel informacion = new JPanel(new BorderLayout(0, 8));
        informacion.setOpaque(false);
        informacion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 2, 0, 0, Estilo.BORDE),
                BorderFactory.createEmptyBorder(2, 18, 2, 4)));
        informacion.add(turno, BorderLayout.NORTH);
        informacion.add(descripcionHabilidad, BorderLayout.CENTER);

        JPanel barraInferior = new JPanel(new BorderLayout(16, 0));
        barraInferior.setBackground(Estilo.PANEL);
        barraInferior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, Estilo.ORO),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        barraInferior.setPreferredSize(new Dimension(0, 142));
        barraInferior.add(actorYAcciones, BorderLayout.WEST);
        barraInferior.add(informacion, BorderLayout.CENTER);

        panelEquipo1.setPreferredSize(new Dimension(250, 0));
        panelEquipo2.setPreferredSize(new Dimension(250, 0));
        campoBatalla.setPreferredSize(new Dimension(850, 620));
        add(panelEquipo1, BorderLayout.WEST);
        add(campoBatalla, BorderLayout.CENTER);
        add(panelEquipo2, BorderLayout.EAST);
        add(barraInferior, BorderLayout.SOUTH);

        Teclado.enfocarAlMostrar(this, this);
        for (int i = 0; i < 3; i++) {
            int indice = i;
            Runnable usar = () -> {
                if (indice < acciones.getComponentCount()
                        && acciones.getComponent(indice) instanceof JButton boton) {
                    boton.doClick();
                }
            };
            Teclado.atajo(this, java.awt.event.KeyEvent.VK_1 + i, 0, usar);
            Teclado.atajo(this, java.awt.event.KeyEvent.VK_NUMPAD1 + i, 0, usar);
        }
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
        Equipo ganador = resultado != null ? resultado.getEquipoGanador() : null;
        campoBatalla.mostrarGanador(ganador == null ? null
                : "¡Gana el equipo " + (ganador == Equipo.Team1 ? "1" : "2") + "!");

        List<HabilidadDTO> habilidadesDisponibles = new ArrayList<>();
        List<JugadorDTO> jugadoresDelEquipo1 = new ArrayList<>();
        List<JugadorDTO> jugadoresDelEquipo2 = new ArrayList<>();
        Map<String, Integer> indicesColorJugador = new java.util.HashMap<>();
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
            indicesColorJugador.put(jugador.getId(), indiceJugador);
            if (jugador.getEquipo() == Equipo.Team1) {
                jugadoresDelEquipo1.add(jugador);
            } else if (jugador.getEquipo() == Equipo.Team2) {
                jugadoresDelEquipo2.add(jugador);
            }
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
        actualizarPanelEquipo(jugadoresEquipo1, "Equipo 1",
                jugadoresDelEquipo1, indicesColorJugador, idJugadorTurno);
        actualizarPanelEquipo(jugadoresEquipo2, "Equipo 2",
                jugadoresDelEquipo2, indicesColorJugador, idJugadorTurno);
        boolean partidaFinalizada = resultado != null && resultado.getEquipoGanador() != null;
        actualizarAnimatronicoTurno(partidaFinalizada ? null : animatronicoTurno);
        if (resultado != null && resultado.getEquipoGanador() != null) {
            turno.setText("Partida finalizada - gana " + resultado.getEquipoGanador());
            turno.setForeground(Estilo.ORO);
            esMiTurno = false;
        } else if (jugadorTurno != null) {
            String prefijo = Objects.equals(jugadorTurno.getId(), idJugador)
                    ? "Tu turno" : "Turno de " + jugadorTurno.getNombre();
            turno.setText(prefijo);
            turno.setForeground(PaletaJugadores.color(jugadores.indexOf(jugadorTurno)));
        } else {
            turno.setText("Esperando el siguiente turno...");
            turno.setForeground(Color.WHITE);
        }
        actualizarAcciones(habilidadesDisponibles, esMiTurno);

        if (error != null && !error.equals(ultimoMensajeError)) {
            ultimoMensajeError = error;
            JOptionPane.showMessageDialog(this, error, "Servidor", JOptionPane.WARNING_MESSAGE);
        } else if (error == null) {
            ultimoMensajeError = null;
        }
    }

    private void actualizarAnimatronicoTurno(AnimatronicoDTO animatronico) {
        animatronicoAtacante = animatronico;
        if (animatronico == null || animatronico.getTipo() == null) {
            iconoAnimatronicoTurno.setIcon(null);
            nombreAnimatronicoTurno.setText("Esperando turno...");
            nombreAnimatronicoTurno.setToolTipText(null);
            return;
        }
        nombreAnimatronicoTurno.setText(animatronico.getTipo().name());
        iconoAnimatronicoTurno.setIcon(crearIconoAnimatronico(animatronico.getTipo(), 36));
        nombreAnimatronicoTurno.setToolTipText("Animatronico al que le corresponde atacar");
    }

    private void configurarPanelEquipo(JPanel panel, JPanel lista, String titulo) {
        panel.removeAll();
        panel.setBackground(Estilo.NOCHE);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);
        JLabel encabezado = new JLabel(titulo);
        encabezado.setForeground(new Color(238, 241, 247));
        encabezado.setFont(Estilo.titulo(22));
        encabezado.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.ORO));
        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(lista, BorderLayout.CENTER);
    }

    private void actualizarPanelEquipo(JPanel lista, String titulo, List<JugadorDTO> jugadores,
            Map<String, Integer> indicesColorJugador, String idJugadorTurno) {
        JPanel panel = lista == jugadoresEquipo1 ? panelEquipo1 : panelEquipo2;
        lista.removeAll();
        if (jugadores.isEmpty()) {
            JLabel vacio = new JLabel("Sin jugadores");
            vacio.setForeground(new Color(145, 151, 162));
            vacio.setBorder(BorderFactory.createEmptyBorder(12, 4, 0, 0));
            lista.add(vacio);
        } else {
            for (JugadorDTO jugador : jugadores) {
                int indice = indicesColorJugador.getOrDefault(jugador.getId(), 0);
                lista.add(crearTarjetaJugador(jugador, indice,
                        Objects.equals(jugador.getId(), idJugadorTurno)));
                lista.add(javax.swing.Box.createVerticalStrut(8));
            }
        }
        configurarPanelEquipo(panel, lista, titulo);
        panel.revalidate();
        panel.repaint();
    }

    private JPanel crearTarjetaJugador(JugadorDTO jugador, int indiceJugador, boolean esTurno) {
        Color colorJugador = PaletaJugadores.color(indiceJugador);
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(esTurno ? Estilo.ORO : colorJugador,
                        esTurno ? 2 : 1),
                BorderFactory.createEmptyBorder(6, 7, 6, 7)));
        String estadoTurno = esTurno ? " (en turno)" : "";
        JLabel nombre = new JLabel((indiceJugador + 1) + ". "
                + jugador.getNombre() + estadoTurno);
        nombre.setForeground(esTurno ? Estilo.ORO : colorJugador);
        nombre.setFont(nombre.getFont().deriveFont(Font.BOLD, 13f));
        nombre.setAlignmentX(LEFT_ALIGNMENT);
        nombre.setToolTipText(PaletaJugadores.nombre(indiceJugador));
        tarjeta.add(nombre);

        AnimatronicoDTO[] grupo = jugador.getGrupo();
        if (grupo != null) {
            for (AnimatronicoDTO animatronico : grupo) {
                if (animatronico == null || animatronico.getTipo() == null) {
                    continue;
                }
                tarjeta.add(crearFilaAnimatronico(animatronico, indiceJugador));
            }
        }
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                Math.max(70, tarjeta.getPreferredSize().height)));
        return tarjeta;
    }

    private JPanel crearFilaAnimatronico(AnimatronicoDTO animatronico, int indiceJugador) {
        JPanel fila = new JPanel(new BorderLayout(4, 1));
        fila.setOpaque(false);
        fila.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        JLabel nombre = new JLabel(animatronico.getTipo().name()
                + (animatronico.isTurnoAnimatronico() ? "  ▶" : ""));
        nombre.setForeground(animatronico.isVivo()
                ? new Color(218, 223, 232) : new Color(145, 148, 157));
        nombre.setFont(nombre.getFont().deriveFont(10.5f));
        int vidaTotal = Math.max(1, animatronico.getVidaTotal());
        int vida = Math.max(0, Math.min(vidaTotal, animatronico.getVidaActual()));
        JLabel vidaTexto = new JLabel(vida + "/" + vidaTotal);
        vidaTexto.setForeground(new Color(180, 187, 199));
        vidaTexto.setFont(vidaTexto.getFont().deriveFont(9f));
        JPanel linea = new JPanel(new BorderLayout());
        linea.setOpaque(false);
        linea.add(nombre, BorderLayout.CENTER);
        linea.add(vidaTexto, BorderLayout.EAST);
        JProgressBar barraVida = new JProgressBar(0, vidaTotal);
        barraVida.setValue(vida);
        barraVida.setPreferredSize(new Dimension(10, 9));
        barraVida.setUI(new javax.swing.plaf.basic.BasicProgressBarUI());
        barraVida.setBorderPainted(false);
        barraVida.setStringPainted(false);
        barraVida.setBackground(new Color(20, 22, 28));
        barraVida.setForeground(!animatronico.isVivo() ? new Color(110, 75, 78)
                : porcentajeVida(vida, vidaTotal) < 0.25 ? new Color(224, 78, 76)
                : porcentajeVida(vida, vidaTotal) < 0.55 ? new Color(234, 173, 65)
                : new Color(79, 190, 100));
        JPanel datos = new JPanel(new BorderLayout(4, 1));
        datos.setOpaque(false);
        datos.add(linea, BorderLayout.NORTH);
        datos.add(barraVida, BorderLayout.SOUTH);
        fila.add(datos, BorderLayout.CENTER);
        javax.swing.ImageIcon imagenIcono = crearIconoAnimatronico(animatronico.getTipo(), 30);
        if (imagenIcono != null) {
            JLabel icono = new JLabel(imagenIcono);
            icono.setPreferredSize(new Dimension(34, 30));
            fila.add(icono, BorderLayout.WEST);
        }
        fila.setToolTipText("Propietario: " + PaletaJugadores.nombre(indiceJugador)
                + " | Fuerza " + animatronico.getFuerza()
                + " | Armadura " + animatronico.getArmadura());
        return fila;
    }

    private double porcentajeVida(int vida, int vidaTotal) {
        return vida / (double) vidaTotal;
    }

    private javax.swing.ImageIcon crearIconoAnimatronico(
            org.enums.TipoAnimatronico tipo, int tamano) {
        String nombreIcono = AnimatronicoSprite.nombreArchivoIcono(tipo.name());
        String ruta = "/iconos/" + nombreIcono + "_ico.png";
        java.net.URL recurso = getClass().getResource(ruta);
        if (recurso == null) {
            throw new IllegalStateException("No se encontro el icono del animatronico "
                    + tipo.name() + ": " + ruta);
        }
        javax.swing.ImageIcon imagen = new javax.swing.ImageIcon(recurso);
        return new javax.swing.ImageIcon(imagen.getImage()
                .getScaledInstance(tamano, tamano, java.awt.Image.SCALE_SMOOTH));
    }

    private void actualizarAcciones(List<HabilidadDTO> habilidades, boolean esMiTurno) {
        acciones.removeAll();
        for (HabilidadDTO habilidad : habilidades) {
            if (habilidad == null || habilidad.getTipo() == null) {
                continue;
            }
            JButton boton = new JButton("<html><center>[" + (acciones.getComponentCount() + 1) + "] "
                    + habilidad.getTipo().name()
                    + "<br>Poder " + habilidad.getPoder() + "</center></html>");
            Estilo.boton(boton, Estilo.MORADO);
            boton.setEnabled(esMiTurno);
            boton.setFocusable(false);
            boton.setToolTipText(habilidad.getDescripcion() == null
                    ? habilidad.getTipo().name() : habilidad.getDescripcion());
            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    descripcionHabilidad.setText(habilidad.getTipo().name()
                            + "  ·  Poder " + habilidad.getPoder() + "\n"
                            + Objects.toString(habilidad.getDescripcion(),
                                    "Sin descripción disponible."));
                }
            });
            boton.addActionListener(e -> atacar(habilidad.getTipo()));
            acciones.add(boton);
        }
        if (habilidades.isEmpty()) {
            JLabel sinHabilidades = new JLabel(
                    esMiTurno ? "No hay habilidades disponibles." : "Esperando tu turno.");
            sinHabilidades.setForeground(new Color(207, 217, 229));
            acciones.add(sinHabilidades);
            descripcionHabilidad.setText(
                    "Pasa el cursor sobre una habilidad para consultar sus detalles.");
        }
        acciones.revalidate();
        acciones.repaint();
    }

    private void atacar(TipoHabilidad habilidad) {
        if (animatronicoAtacante != null) {
            vista.atacar(animatronicoAtacante.getIdAnimatronico(), habilidad);
        }
    }
}