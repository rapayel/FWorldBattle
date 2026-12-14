package org.presentacion.mvc.paneles;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

final class AnimatronicoSprite {
    private static final Config DEFAULT_CONFIG =
            new Config(2, 3, 250, 248, 11, 2, 2, 253, 250, 248, 11, 2, 40, 40);
    private static final Map<String, Config> CONFIGS = Map.ofEntries(
            Map.entry("WitheredFreddy", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("WitheredChica", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("WitheredFoxy", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("NightmareChica", new Config(2, 3, 250, 248, 11, 2, 2, 253, 250, 248, 12, 2, 40, 40)),
            Map.entry("NightmareFoxy", new Config(2, 3, 250, 248, 11, 2, 2, 253, 250, 248, 12, 2, 40, 40)),
            Map.entry("JJ", new Config(2, 3, 250, 248, 11, 2, 2, 253, 250, 248, 16, 2, 40, 40)),
            Map.entry("PhantomPuppet", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("PhantomBB", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("PhantomMangle", new Config(2, 3, 250, 248, 12, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("ShadowFreddy", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("Puppet", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("GoldenFreddy", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("Paperpals", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("Endo01", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("Endo02", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("Endoplush", new Config(2, 3, 250, 248, 12, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("Animdude", new Config(2, 0, 250, 250, 10, 2, 2, 0, 250, 248, 10, 2, 40, 40)),
            Map.entry("Coffee", new Config(4, 4, 199, 147, 9, 4, 4, 157, 197, 147, 12, 6, 40, 40)),
            Map.entry("CryingChild", new Config(2, 3, 250, 248, 10, 2, 2, 253, 250, 248, 12, 2, 40, 40)),
            Map.entry("Fredbear", new Config(2, 3, 250, 298, 10, 2, 2, 303, 250, 298, 11, 2, 40, 40)),
            Map.entry("FuntimeFoxy", new Config(2, 3, 250, 248, 12, 2, 2, 253, 250, 248, 11, 2, 40, 45)),
            Map.entry("JackOBonnie", new Config(2, 3, 250, 248, 11, 2, 2, 253, 250, 248, 12, 2, 40, 40)),
            Map.entry("JackOChica", new Config(4, 4, 249, 248, 11, 4, 4, 257, 254, 258, 12, 4, 40, 40)),
            Map.entry("MrChipper", new Config(5, 4, 248, 249, 9, 5, 5, 257, 248, 249, 10, 5, 40, 40)),
            Map.entry("Nightmare", new Config(2, 1, 250, 300, 12, 2, 2, 303, 250, 300, 13, 2, 40, 40)),
            Map.entry("NightmareFredbear", new Config(2, 1, 250, 300, 12, 2, 2, 303, 250, 300, 11, 2, 40, 40)),
            Map.entry("NightmareBB", new Config(2, 3, 250, 247, 10, 2, 2, 253, 250, 247, 10, 2, 40, 40)),
            Map.entry("NightmarePuppet", new Config(2, 0, 250, 248, 9, 2, 2, 252, 250, 248, 11, 2, 40, 40)),
            Map.entry("Plushtrap", new Config(2, 1, 250, 248, 10, 2, 2, 505, 250, 248, 11, 2, 40, 40)),
            Map.entry("Purpleguy", new Config(2, 3, 250, 247, 2, 2, 2, 253, 250, 248, 11, 2, 500, 40)),
            Map.entry("SpringBonnie", new Config(2, 1, 250, 300, 12, 2, 2, 303, 250, 300, 13, 2, 40, 40)),
            Map.entry("Springtrap", new Config(2, 3, 250, 247, 12, 2, 2, 253, 250, 248, 11, 2, 40, 40)),
            Map.entry("TheFan", new Config(2, 1, 100, 100, 5, 2, 2, 1, 100, 100, 5, 2, 40, 40))
    );

    private final String id;
    private final String tipo;
    private final List<BufferedImage> quieto;
    private final List<BufferedImage> ataque;
    private final int delayQuieto;
    private final int delayAtaque;
    private int x;
    private int y;
    private int frame;
    private long ultimoCambioFrame = System.nanoTime();
    private boolean invertido;
    private boolean derrotado;
    private boolean atacando;
    private Color colorPropietario = Color.WHITE;
    private int numeroPropietario;

    AnimatronicoSprite(String id, String tipo) {
        this.id = id;
        this.tipo = tipo;
        String nombreSprite = normalizarNombreSprite(tipo);
        Config config = CONFIGS.getOrDefault(nombreSprite, DEFAULT_CONFIG);
        BufferedImage hoja = cargarHoja(nombreSprite);
        quieto = hoja == null ? List.of() : extraerFrames(hoja, nombreSprite, config.x1, config.y1,
                config.ancho1, config.alto1, config.frames1, config.gap1);
        ataque = hoja == null ? List.of() : extraerFrames(hoja, nombreSprite, config.x2, config.y2,
                config.ancho2, config.alto2, config.frames2, config.gap2);
        delayQuieto = Math.max(16, config.delayQuieto);
        delayAtaque = Math.max(16, config.delayAtaque);
    }

    String getId() {
        return id;
    }

    void setBounds(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void setInvertido(boolean invertido) {
        this.invertido = invertido;
    }

    void setPropietario(Color color, int numero) {
        colorPropietario = color;
        numeroPropietario = numero;
    }

    void actualizarEstado(boolean vivo) {
        boolean nuevoEstadoDerrotado = !vivo;
        if (derrotado != nuevoEstadoDerrotado) {
            derrotado = nuevoEstadoDerrotado;
            atacando = false;
            frame = 0;
            ultimoCambioFrame = System.nanoTime();
        }
    }

    void iniciarAtaque() {
        if (!derrotado && !ataque.isEmpty()) {
            atacando = true;
            frame = 0;
            ultimoCambioFrame = System.nanoTime();
        }
    }

    boolean actualizar(long ahora) {
        if (derrotado) {
            return false;
        }
        List<BufferedImage> frames = atacando ? ataque : quieto;
        int delay = atacando ? delayAtaque : delayQuieto;
        long duracionFrame = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(delay);
        if (frames.isEmpty() || ahora - ultimoCambioFrame < duracionFrame) {
            return false;
        }
        boolean cambioFrame = false;
        while (ahora - ultimoCambioFrame >= duracionFrame) {
            ultimoCambioFrame += duracionFrame;
            if (atacando && frame == frames.size() - 1) {
                atacando = false;
                frame = 0;
            } else {
                frame = (frame + 1) % frames.size();
            }
            cambioFrame = true;
            frames = atacando ? ataque : quieto;
            delay = atacando ? delayAtaque : delayQuieto;
            duracionFrame = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(delay);
        }
        return cambioFrame;
    }

    void sincronizarReloj(long ahora) {
        ultimoCambioFrame = ahora;
    }

    void dibujar(Graphics2D g, BufferedImage lapida) {
        if (derrotado) {
            dibujarImagen(g, lapida);
            dibujarIndicadorPropietario(g);
            return;
        }
        List<BufferedImage> frames = atacando ? ataque : quieto;
        if (!frames.isEmpty()) {
            dibujarImagen(g, frames.get(frame));
        } else {
            dibujarMarcadorSinSprite(g);
        }
        dibujarIndicadorPropietario(g);
    }

    private void dibujarIndicadorPropietario(Graphics2D g) {
        if (numeroPropietario <= 0) {
            return;
        }
        int diametro = 22;
        g.setColor(new Color(10, 14, 22, 220));
        g.fillOval(x + 5, y + 5, diametro, diametro);
        g.setColor(colorPropietario);
        g.setStroke(new BasicStroke(3));
        g.drawOval(x + 5, y + 5, diametro, diametro);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        String numero = Integer.toString(numeroPropietario);
        int textoX = x + 5 + (diametro - g.getFontMetrics().stringWidth(numero)) / 2;
        g.drawString(numero, textoX, y + 21);
    }

    private void dibujarMarcadorSinSprite(Graphics2D g) {
        g.setColor(new Color(20, 26, 36, 220));
        g.fillRoundRect(x + 15, y + 65, 220, 90, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        int textoX = x + (250 - g.getFontMetrics().stringWidth(tipo)) / 2;
        g.drawString(tipo, textoX, y + 115);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        String sinSprite = "sprite no disponible";
        int avisoX = x + (250 - g.getFontMetrics().stringWidth(sinSprite)) / 2;
        g.drawString(sinSprite, avisoX, y + 137);
    }

    private void dibujarImagen(Graphics2D g, BufferedImage imagen) {
        if (imagen == null) {
            return;
        }
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        if (invertido) {
            g.drawImage(imagen, x + ancho, y, -ancho, alto, null);
        } else {
            g.drawImage(imagen, x, y, null);
        }
    }

    static String normalizarNombreSprite(String tipo) {
        return switch (tipo) {
            case "PapperPals" -> "Paperpals";
            case "ToyFoxy" -> "FuntimeFoxy";
            case "FredBear" -> "Fredbear";
            case "PurpleGuy" -> "Purpleguy";
            default -> tipo;
        };
    }

    static String nombreArchivoIcono(String tipo) {
        String normalizado = normalizarNombreSprite(tipo);
        return "MrChipper".equals(normalizado)
                ? normalizado
                : normalizado.toLowerCase(java.util.Locale.ROOT);
    }

    private static BufferedImage cargarHoja(String tipo) {
        String ruta = "/animatronicos/" + tipo + ".png";
        URL recurso = AnimatronicoSprite.class.getResource(ruta);
        if (recurso == null) {
            System.err.println("No se encontro el sprite sheet " + ruta
                    + "; se mostrara un marcador para " + tipo + ".");
            return null;
        }
        try {
            BufferedImage imagen = ImageIO.read(recurso);
            if (imagen == null) {
                throw new IllegalStateException("El sprite sheet no es una imagen valida: " + ruta);
            }
            return imagen;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el sprite sheet: " + ruta, e);
        }
    }

    private static List<BufferedImage> extraerFrames(BufferedImage hoja, String tipo,
            int x, int y, int ancho, int alto, int cantidad, int gap) {
        String ruta = "/animatronicos/" + tipo + ".png";
        List<BufferedImage> frames = new ArrayList<>(cantidad);
        for (int i = 0; i < cantidad; i++) {
            int frameX = x + i * (ancho + gap);
            if (frameX + ancho > hoja.getWidth() || y + alto > hoja.getHeight()) {
                throw new IllegalStateException("Configuracion de frames fuera de la imagen: " + ruta);
            }
            BufferedImage frame = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = frame.createGraphics();
            g.drawImage(hoja, 0, 0, ancho, alto,
                    frameX, y, frameX + ancho, y + alto, null);
            g.dispose();
            frames.add(frame);
        }
        return frames;
    }

    private static final class Config {
        private final int x1;
        private final int y1;
        private final int ancho1;
        private final int alto1;
        private final int frames1;
        private final int gap1;
        private final int x2;
        private final int y2;
        private final int ancho2;
        private final int alto2;
        private final int frames2;
        private final int gap2;
        private final int delayQuieto;
        private final int delayAtaque;

        private Config(int x1, int y1, int ancho1, int alto1, int frames1, int gap1,
                int x2, int y2, int ancho2, int alto2, int frames2, int gap2,
                int delayQuieto, int delayAtaque) {
            this.x1 = x1;
            this.y1 = y1;
            this.ancho1 = ancho1;
            this.alto1 = alto1;
            this.frames1 = frames1;
            this.gap1 = gap1;
            this.x2 = x2;
            this.y2 = y2;
            this.ancho2 = ancho2;
            this.alto2 = alto2;
            this.frames2 = frames2;
            this.gap2 = gap2;
            this.delayQuieto = delayQuieto;
            this.delayAtaque = delayAtaque;
        }
    }
}
