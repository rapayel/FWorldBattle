package org.presentacion.mvc.paneles;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;
import org.dtos.AnimatronicoDTO;
import org.dtos.JugadorDTO;
import org.dtos.ParticipanteDTO;
import org.dtos.ResultadoAtaqueDTO;
import org.enums.Equipo;

final class PanelCampoBatalla extends JPanel {
    private static final int ANCHO_LOGICO = 1000;
    private static final int ALTO_LOGICO = 800;
    private static final int[][] POSICIONES_TEAM_1 = {
        {0, 20}, {60, 200}, {0, 300}, {30, 415},
        {175, 80}, {250, 185}, {215, 345}, {200, 475}
    };
    private static final int[][] POSICIONES_TEAM_2 = {
        {750, 20}, {690, 200}, {750, 300}, {720, 415},
        {575, 80}, {500, 185}, {535, 345}, {550, 475}
    };

    private final Map<String, AnimatronicoSprite> sprites = new LinkedHashMap<>();
    private final Timer timer;
    private BufferedImage fondo;
    private BufferedImage lapida;
    private String rutaFondo;
    private String ultimaAccionAnimada;
    private String textoGanador;

    PanelCampoBatalla() {
        setOpaque(true);
        setBackground(new Color(10, 14, 22));
        timer = new Timer(16, e -> {
            long ahora = System.nanoTime();
            boolean cambioFrame = false;
            for (AnimatronicoSprite sprite : sprites.values()) {
                cambioFrame |= sprite.actualizar(ahora);
            }
            if (cambioFrame) {
                repaint();
            }
        });
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    sincronizarRelojes();
                    timer.start();
                } else {
                    timer.stop();
                    sincronizarRelojes();
                }
            }
        });
        cargarLapida();
    }

    void actualizar(List<JugadorDTO> jugadores, String rutaCampo, ResultadoAtaqueDTO resultado) {
        cargarFondo(rutaCampo);
        Set<String> idsPresentes = new HashSet<>();
        Map<Equipo, Integer> jugadoresPorEquipo = new HashMap<>();
        int indiceJugadorGlobal = 0;
        if (jugadores != null) {
            for (JugadorDTO jugador : jugadores) {
                if (jugador == null || jugador.getEquipo() == null || jugador.getGrupo() == null) {
                    continue;
                }
                int indiceJugador = jugadoresPorEquipo.getOrDefault(jugador.getEquipo(), 0);
                int[][] posiciones = jugador.getEquipo() == Equipo.Team1
                        ? POSICIONES_TEAM_1 : POSICIONES_TEAM_2;
                boolean invertido = jugador.getEquipo() == Equipo.Team1;
                AnimatronicoDTO[] grupo = jugador.getGrupo();
                for (int i = 0; i < grupo.length; i++) {
                    AnimatronicoDTO animatronico = grupo[i];
                    if (animatronico == null || animatronico.getTipo() == null
                            || animatronico.getIdAnimatronico() == null) {
                        continue;
                    }
                    String id = animatronico.getIdAnimatronico();
                    idsPresentes.add(id);
                    AnimatronicoSprite sprite = sprites.computeIfAbsent(id,
                            key -> new AnimatronicoSprite(key, animatronico.getTipo().name()));
                    int indicePosicion = indiceJugador * 4 + i;
                    if (indicePosicion < posiciones.length) {
                        sprite.setBounds(posiciones[indicePosicion][0], posiciones[indicePosicion][1]);
                        sprite.setInvertido(invertido);
                    }
                    sprite.setPropietario(
                            PaletaJugadores.color(indiceJugadorGlobal), indiceJugadorGlobal + 1);
                    sprite.actualizarEstado(animatronico.isVivo());
                }
                jugadoresPorEquipo.put(jugador.getEquipo(), indiceJugador + 1);
                indiceJugadorGlobal++;
            }
        }
        sprites.keySet().retainAll(idsPresentes);
        actualizarAnimacionAtaque(resultado);
        repaint();
    }

    void mostrarGanador(String texto) {
        textoGanador = texto;
        repaint();
    }

    private void actualizarAnimacionAtaque(ResultadoAtaqueDTO resultado) {
        if (resultado == null) {
            return;
        }
        ParticipanteDTO atacante = resultado != null ? resultado.getAtacante() : null;
        AnimatronicoDTO animatronico = atacante != null ? atacante.getAnimatronico() : null;
        if (animatronico == null || animatronico.getIdAnimatronico() == null) {
            ultimaAccionAnimada = null;
            return;
        }
        String firma = crearFirmaAccion(resultado, animatronico);
        if (!firma.equals(ultimaAccionAnimada)) {
            AnimatronicoSprite sprite = sprites.get(animatronico.getIdAnimatronico());
            if (sprite != null) {
                sprite.iniciarAtaque();
            }
            ultimaAccionAnimada = firma;
        }
    }

    private String crearFirmaAccion(ResultadoAtaqueDTO resultado, AnimatronicoDTO atacante) {
        StringBuilder firma = new StringBuilder(atacante.getIdAnimatronico())
                .append('|').append(resultado.getIdJugadorTurnoActual());
        if (resultado.getAfectados() != null) {
            for (ParticipanteDTO afectado : resultado.getAfectados()) {
                if (afectado != null && afectado.getAnimatronico() != null) {
                    AnimatronicoDTO anim = afectado.getAnimatronico();
                    firma.append('|').append(anim.getIdAnimatronico())
                            .append(':').append(anim.getVidaActual());
                }
            }
        }
        return firma.toString();
    }

    private void cargarFondo(String ruta) {
        if (ruta == null || ruta.equals(rutaFondo)) {
            return;
        }
        fondo = leerImagen(ruta);
        rutaFondo = ruta;
    }

    private void cargarLapida() {
        lapida = leerImagen("/extras/lapida.png");
    }

    private void sincronizarRelojes() {
        long ahora = System.nanoTime();
        for (AnimatronicoSprite sprite : sprites.values()) {
            sprite.sincronizarReloj(ahora);
        }
    }

    private BufferedImage leerImagen(String ruta) {
        URL recurso = getClass().getResource(ruta);
        if (recurso == null) {
            throw new IllegalStateException("No se encontro el recurso de imagen: " + ruta);
        }
        try {
            BufferedImage imagen = ImageIO.read(recurso);
            if (imagen == null) {
                throw new IllegalStateException("El recurso no es una imagen valida: " + ruta);
            }
            return imagen;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la imagen: " + ruta, e);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        if (fondo != null) {
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), null);
        }
        g.setColor(new Color(18, 12, 30, 90));
        g.fillRect(0, 0, getWidth(), getHeight());
        double escala = Math.min(getWidth() / (double) ANCHO_LOGICO,
                getHeight() / (double) ALTO_LOGICO);
        Graphics2D escena = (Graphics2D) g.create();
        escena.translate((getWidth() - ANCHO_LOGICO * escala) / 2,
                (getHeight() - ALTO_LOGICO * escala) / 2);
        escena.scale(escala, escala);
        for (AnimatronicoSprite sprite : sprites.values()) {
            sprite.dibujar(escena, lapida);
        }
        escena.dispose();
        if (textoGanador != null) {
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int medio = getHeight() / 2;
            g.setColor(new Color(18, 12, 30, 220));
            g.fillRect(0, medio - 70, getWidth(), 140);
            g.setFont(Estilo.titulo(56));
            g.setColor(Estilo.ORO);
            int x = (getWidth() - g.getFontMetrics().stringWidth(textoGanador)) / 2;
            g.drawString(textoGanador, x, medio + 20);
        }
        g.dispose();
    }
}