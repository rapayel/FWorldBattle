package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Transparency;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

public final class PanelTitulo extends JPanel {
    private static final long DURACION_ANIMACION_NS = 1_800_000_000L;
    private static final int ANCHO_MAXIMO_TITULO = 760;
    private static final int ANCHO_MAXIMO_PERSONAJES = 650;

    private final BufferedImage fondoOriginal;
    private final BufferedImage tituloOriginal;
    private final BufferedImage personajesOriginal;

    // Imágenes pre-escaladas y optimizadas para hardware
    private BufferedImage fondoCache;
    private BufferedImage tituloCache;
    private BufferedImage personajesCache;
    private int cacheAncho = -1;
    private int cacheAlto = -1;

    // Coordenadas precalculadas
    private int xTituloFinal;
    private int yTitulo;
    private int xTituloInicial;
    private int xPersonajes;
    private int yPersonajesFinal;
    private int yPersonajesInicial;

    private int xTituloActual;
    private int yPersonajesActual;
    private final Rectangle regionAnterior = new Rectangle();

    private final JButton jugar = new JButton("JUGAR");
    private final Timer animacion;
    private long inicioAnimacion;
    private double progreso;
    private boolean iniciada;

    public PanelTitulo(Runnable alJugar) {
        if (alJugar == null) {
            throw new IllegalArgumentException("La accion para iniciar el juego es obligatoria.");
        }
        fondoOriginal = cargarImagen("/extras/fondotitulo.png");
        tituloOriginal = recortarAreaVisible(cargarImagen("/extras/titulo.png"));
        personajesOriginal = recortarAreaVisible(cargarImagen("/extras/animatronicostitulo.png"));

        setLayout(new BorderLayout());
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        configurarBoton(alJugar);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        pie.add(jugar);
        add(pie, BorderLayout.SOUTH);

        jugar.setVisible(false);

        // 8ms (~120 ticks/s) evita saltos por imprecision del Timer de Swing
        animacion = new Timer(8, e -> actualizarAnimacion());
        animacion.setCoalesce(true);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reconstruirCache(getWidth(), getHeight());
            }
        });

        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) {
                return;
            }
            if (isShowing()) {
                reconstruirCache(getWidth(), getHeight());
                if (!iniciada) {
                    iniciada = true;
                    inicioAnimacion = System.nanoTime();
                }
                if (progreso < 1.0) {
                    animacion.start();
                }
            } else {
                animacion.stop();
            }
        });
    }

    private void configurarBoton(Runnable alJugar) {
        jugar.setForeground(Color.WHITE);
        jugar.setBackground(new Color(198, 38, 58));
        jugar.setFont(jugar.getFont().deriveFont(java.awt.Font.BOLD, 22f));
        jugar.setFocusPainted(false);
        jugar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        jugar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 215, 90), 2, true),
                BorderFactory.createEmptyBorder(10, 52, 10, 52)));
        jugar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                jugar.setBackground(new Color(224, 51, 72));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                jugar.setBackground(new Color(198, 38, 58));
            }
        });
        jugar.addActionListener(e -> alJugar.run());
    }

    private void reconstruirCache(int ancho, int alto) {
        if (ancho <= 0 || alto <= 0 || (ancho == cacheAncho && alto == cacheAlto)) {
            return;
        }
        cacheAncho = ancho;
        cacheAlto = alto;
        fondoCache = escalarCompatible(fondoOriginal, ancho, alto, Transparency.OPAQUE);
        int anchoTitulo = calcularAncho(tituloOriginal, ancho, alto, ANCHO_MAXIMO_TITULO, 0.68);
        int altoTitulo = Math.max(1, (int) Math.round(anchoTitulo
                * (tituloOriginal.getHeight() / (double) tituloOriginal.getWidth())));
        tituloCache = escalarCompatible(tituloOriginal, anchoTitulo, altoTitulo, Transparency.TRANSLUCENT);

        xTituloFinal = (ancho - anchoTitulo) / 2;
        yTitulo = Math.max(18, (int) (alto * 0.035));
        xTituloInicial = -anchoTitulo - 30;
        int anchoPersonajes = calcularAncho(personajesOriginal, ancho, alto,
                ANCHO_MAXIMO_PERSONAJES, 0.54);
        int altoPersonajesDisponible = Math.max(1, alto - yTitulo - altoTitulo - 96);
        int anchoPersonajesPorAlto = (int) Math.floor(altoPersonajesDisponible
                * (personajesOriginal.getWidth() / (double) personajesOriginal.getHeight()));
        anchoPersonajes = Math.max(1, Math.min(anchoPersonajes, anchoPersonajesPorAlto));
        int altoPersonajes = Math.max(1, (int) Math.round(anchoPersonajes
                * (personajesOriginal.getHeight() / (double) personajesOriginal.getWidth())));
        personajesCache = escalarCompatible(personajesOriginal, anchoPersonajes, altoPersonajes, Transparency.TRANSLUCENT);

        xPersonajes = (ancho - anchoPersonajes) / 2;
        yPersonajesFinal = Math.max(yTitulo + altoTitulo + 8, alto - altoPersonajes - 88);
        yPersonajesInicial = alto + 20;

        actualizarPosiciones();
        repaint();
    }

    private void actualizarPosiciones() {
        double t = 1.0 - progreso;
        double movimiento = 1.0 - (t * t * t);
        xTituloActual = (int) Math.round(xTituloInicial + (xTituloFinal - xTituloInicial) * movimiento);
        yPersonajesActual = (int) Math.round(yPersonajesInicial + (yPersonajesFinal - yPersonajesInicial) * movimiento);
    }

    private void actualizarAnimacion() {
        progreso = Math.min(1.0, (System.nanoTime() - inicioAnimacion)
                / (double) DURACION_ANIMACION_NS);

        actualizarPosiciones();

        if (progreso >= 1.0) {
            animacion.stop();
            jugar.setVisible(true);
            repaint();
            return;
        }
        if (tituloCache != null && personajesCache != null) {
            Rectangle actualTitulo = new Rectangle(
                    xTituloActual, yTitulo, tituloCache.getWidth(), tituloCache.getHeight());
            Rectangle actualPersonajes = new Rectangle(
                    xPersonajes, yPersonajesActual, personajesCache.getWidth(), personajesCache.getHeight());

            Rectangle zonaSucia = actualTitulo.union(actualPersonajes);
            if (!regionAnterior.isEmpty()) {
                zonaSucia = zonaSucia.union(regionAnterior);
            }
            regionAnterior.setBounds(actualTitulo.union(actualPersonajes));
            repaint(zonaSucia.x - 4, zonaSucia.y - 4, zonaSucia.width + 8, zonaSucia.height + 8);
        } else {
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) {
            return;
        }
        if (fondoCache == null || ancho != cacheAncho || alto != cacheAlto) {
            reconstruirCache(ancho, alto);
        }
        g.drawImage(fondoCache, 0, 0, null);
        g.drawImage(tituloCache, xTituloActual, yTitulo, null);
        g.drawImage(personajesCache, xPersonajes, yPersonajesActual, null);

        Toolkit.getDefaultToolkit().sync();
    }

    private static BufferedImage escalarCompatible(
            BufferedImage origen, int anchoDestino, int altoDestino, int transparencia) {
        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        BufferedImage destino = gc.createCompatibleImage(
                Math.max(1, anchoDestino), Math.max(1, altoDestino), transparencia);

        Graphics2D g2 = destino.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(origen, 0, 0, anchoDestino, altoDestino, null);
        g2.dispose();
        return destino;
    }

    private static int calcularAncho(
            BufferedImage imagen, int anchoPanel, int altoPanel, int maximo, double proporcion) {
        int ancho = Math.min(maximo, (int) Math.round(anchoPanel * proporcion));
        int altoDisponible = Math.max(1, altoPanel - 150);
        double escalaMaximaPorAlto = altoDisponible / (double) imagen.getHeight();
        return Math.max(1, Math.min(ancho,
                (int) Math.floor(imagen.getWidth() * escalaMaximaPorAlto)));
    }

    private static BufferedImage cargarImagen(String ruta) {
        URL recurso = PanelTitulo.class.getResource(ruta);
        if (recurso == null) {
            throw new IllegalStateException("No se encontro el recurso requerido: " + ruta);
        }
        try {
            BufferedImage imagen = ImageIO.read(recurso);
            if (imagen == null) {
                throw new IllegalStateException("El recurso no es una imagen valida: " + ruta);
            }
            return imagen;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el recurso: " + ruta, e);
        }
    }

    private static BufferedImage recortarAreaVisible(BufferedImage imagen) {
        int minX = imagen.getWidth();
        int minY = imagen.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < imagen.getHeight(); y++) {
            for (int x = 0; x < imagen.getWidth(); x++) {
                if ((imagen.getRGB(x, y) >>> 24) > 16) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            return imagen;
        }
        int margen = 12;
        minX = Math.max(0, minX - margen);
        minY = Math.max(0, minY - margen);
        maxX = Math.min(imagen.getWidth() - 1, maxX + margen);
        maxY = Math.min(imagen.getHeight() - 1, maxY + margen);
        return imagen.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }
}