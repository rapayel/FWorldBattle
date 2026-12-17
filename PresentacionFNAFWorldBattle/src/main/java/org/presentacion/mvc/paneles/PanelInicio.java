package org.presentacion.mvc.paneles;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.Objects;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import org.presentacion.mvc.VistaJuego;

/**
 * 
 * @author lagar
 */
public final class PanelInicio extends JPanel {
    private static final String[] AVATARES = {
        "/avatars/BuzzContento.jpg", "/avatars/Dinosaurio.jpg",
        "/avatars/FlinLoco.jpg", "/avatars/gatomojado.jpg",
        "/avatars/MeTiroAlBarranco.jpg", "/avatars/mondongo.jpg",
        "/avatars/Muchacho.jpg", "/avatars/oruga.jpg",
        "/avatars/OstinMMMMM.jpg", "/avatars/pabloncho.jpg",
        "/avatars/PerroVienam.jpg", "/avatars/QueV.jpg",
        "/avatars/RicoFuna.jpg", "/avatars/SimbaRico.jpg",
        "/avatars/Tememos.jpg", "/avatars/TortasDePapaya.jpg"
    };
    private static final String[] NOMBRES_AVATARES = {
        "Buzz Contento", "Dinosaurio", "Flin Loco", "Gato mojado",
        "Me Tiro Al Barranco", "Mondongo", "Muchacho", "Oruga",
        "Ostin MMMMM", "Pabloncho", "Perro Vienam", "Que V",
        "Rico Funa", "Simba Rico", "Tememos", "Tortas de Papaya"
    };
    private static final String[] CANCIONES = {
        "/musica/BattleAdventure.wav", "/musica/BattleSnowpier.wav",
        "/musica/BossBattle.wav", "/musica/BossStoneCold.wav"
    };
    private static final String[] NOMBRES_CANCIONES = {
        "Battle Adventure", "Battle Snowpier", "Boss Battle", "Boss Stone Cold"
    };
    private static final String[] CAMPOS = {"/escenarios/Valle.png", "/escenarios/ValleInvernal.png",
        "/escenarios/BosqueTalado.png", "/escenarios/BosqueEmbrujado.png", "/escenarios/MarNenufar.png",
        "/escenarios/Mina.png", "/escenarios/Birthday.png", "/escenarios/ValleCursed.png",
        "/escenarios/BirthdayCursed.png", "/escenarios/Interrogante.png"};
    private static final String[] NOMBRES_CAMPOS = {
        "Valle", "Valle Invernal", "Bosque Talado", "Bosque Embrujado",
        "Mar Nenufar", "Mina", "Birthday", "Valle Cursed",
        "Birthday Cursed", "Interrogante"
    };

    private static final int AVATARES_POR_PAGINA = 8;
    private static final int CAMPOS_POR_PAGINA = 4;
    private static final int CANCIONES_POR_PAGINA = 4;

    private final VistaJuego vista;
    private final JTextField nombre = new JTextField("Jugador", 14);
    private final JTextField host = new JTextField("localhost", 13);
    private final JTextField puerto = new JTextField("5000", 13);
    private final JLabel ficha = new JLabel();
    private final JLabel estado = new JLabel(" ", JLabel.CENTER);
    private final JToggleButton escuchar = new JToggleButton("▶ Escuchar");
    private final Image fondo;
    private int avatar;
    private int musica;
    private int campo;
    private Clip muestra;

    public PanelInicio(VistaJuego vista) {
        this.vista = vista;
        this.fondo = new ImageIcon(Objects.requireNonNull(
                getClass().getResource("/extras/fondotitulo.png"))).getImage();
        setLayout(new BorderLayout());

        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.gridwidth = 2;
        c.gridx = 0;
        c.gridy = 0;
        JLabel titulo = new JLabel("FNAF WORLD BATTLE");
        titulo.setForeground(Estilo.ORO);
        titulo.setFont(Estilo.titulo(44));
        contenido.add(titulo, c);
        c.gridwidth = 1;
        c.gridy = 1;
        c.fill = GridBagConstraints.BOTH;
        contenido.add(crearConexion(), c);
        c.gridx = 1;
        contenido.add(crearJugador(), c);

        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(null);
        desplazamiento.setOpaque(false);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        add(desplazamiento);
        Teclado.enfocarAlMostrar(this, nombre);
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                detenerMuestra();
            }
        });
    }

    private JPanel crearConexion() {
        JPanel p = Estilo.tarjeta(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        GridBagConstraints c = columna();
        p.add(encabezado("Conexión"), c);
        Estilo.campo(host);
        Estilo.campo(puerto);
        p.add(etiqueta("IP del servidor"), c);
        p.add(host, c);
        p.add(etiqueta("Puerto"), c);
        p.add(puerto, c);

        JButton crear = new JButton("Crear partida");
        JButton unirse = new JButton("Solicitar unirse");
        Estilo.boton(crear, Estilo.ORO);
        Estilo.boton(unirse, Estilo.MORADO);
        crear.addActionListener(e -> enviar(true));
        unirse.addActionListener(e -> enviar(false));
        int ctrl = java.awt.event.InputEvent.CTRL_DOWN_MASK;
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_N, ctrl, crear::doClick);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_U, ctrl, unirse::doClick);
        Teclado.atajo(this, java.awt.event.KeyEvent.VK_E, ctrl, escuchar::doClick);
        c.insets = new Insets(20, 0, 0, 0);
        p.add(crear, c);
        c.insets = new Insets(8, 0, 0, 0);
        p.add(unirse, c);
        estado.setForeground(Estilo.CREMA);
        c.weighty = 1;
        p.add(estado, c);
        return p;
    }

    private JPanel crearJugador() {
        JPanel p = Estilo.tarjeta(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel perfil = new JPanel(new GridBagLayout());
        perfil.setOpaque(false);
        JPanel partida = new JPanel(new GridBagLayout());
        partida.setOpaque(false);
        GridBagConstraints columnas = new GridBagConstraints();
        columnas.fill = GridBagConstraints.HORIZONTAL;
        columnas.anchor = GridBagConstraints.NORTH;
        columnas.weightx = 1;
        columnas.weighty = 1;
        p.add(perfil, columnas);
        columnas.insets = new Insets(0, 24, 0, 0);
        p.add(partida, columnas);
        GridBagConstraints c = columna();

        ficha.setForeground(Estilo.CREMA);
        ficha.setFont(Estilo.titulo(26));
        ficha.setIconTextGap(16);
        perfil.add(ficha, c);
        perfil.add(etiqueta("Tu nombre"), c);
        Estilo.campo(nombre);
        perfil.add(nombre, c);
        nombre.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarFicha();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarFicha();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarFicha();
            }
        });

        perfil.add(etiqueta("Avatar"), c);
        JToggleButton[] avatares = new JToggleButton[AVATARES.length];
        for (int i = 0; i < avatares.length; i++) {
            avatares[i] = new JToggleButton(imagen(AVATARES[i], 72, 72));
            avatares[i].setToolTipText(NOMBRES_AVATARES[i]);
        }
        perfil.add(grupo(avatares, 4, AVATARES_POR_PAGINA, i -> {
            avatar = i;
            actualizarFicha();
        }), c);

        partida.add(etiqueta("Escenario (al crear partida)"), c);
        JToggleButton[] campos = new JToggleButton[CAMPOS.length];
        for (int i = 0; i < campos.length; i++) {
            campos[i] = new JToggleButton(NOMBRES_CAMPOS[i], imagen(CAMPOS[i], 160, 90));
            campos[i].setVerticalTextPosition(SwingConstants.BOTTOM);
            campos[i].setHorizontalTextPosition(SwingConstants.CENTER);
        }
        partida.add(grupo(campos, 2, CAMPOS_POR_PAGINA, i -> campo = i), c);

        partida.add(etiqueta("Música (al crear partida)"), c);
        JToggleButton[] canciones = new JToggleButton[CANCIONES.length];
        for (int i = 0; i < canciones.length; i++) {
            canciones[i] = new JToggleButton("♪ " + NOMBRES_CANCIONES[i]);
        }
        partida.add(grupo(canciones, 2, CANCIONES_POR_PAGINA, i -> {
            musica = i;
            if (escuchar.isSelected()) {
                reproducirMuestra();
            }
        }), c);
        Estilo.boton(escuchar, Estilo.VERDE);
        escuchar.addActionListener(e -> {
            if (escuchar.isSelected()) {
                reproducirMuestra();
            } else {
                detenerMuestra();
            }
        });
        partida.add(escuchar, c);
        return p;
    }

    private JPanel grupo(JToggleButton[] botones, int columnas, int porPagina,
            java.util.function.IntConsumer alElegir) {
        CardLayout tarjetas = new CardLayout();
        JPanel paginas = new JPanel(tarjetas);
        paginas.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        int total = (botones.length + porPagina - 1) / porPagina;
        for (int pagina = 0; pagina < total; pagina++) {
            JPanel rejilla = new JPanel(new GridLayout(0, columnas, 8, 8));
            rejilla.setOpaque(false);
            for (int i = pagina * porPagina; i < (pagina + 1) * porPagina; i++) {
                if (i >= botones.length) {
                    JPanel hueco = new JPanel();
                    hueco.setOpaque(false);
                    rejilla.add(hueco);
                    continue;
                }
                int indice = i;
                JToggleButton b = botones[i];
                b.setUI(new BasicToggleButtonUI());
                b.setFont(Estilo.texto(Font.BOLD, 13));
                b.setForeground(Estilo.CREMA);
                b.setFocusPainted(false);
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                b.addItemListener(e -> pintarSeleccion(b));
                b.addActionListener(e -> alElegir.accept(indice));
                grupo.add(b);
                rejilla.add(b);
                pintarSeleccion(b);
            }
            paginas.add(rejilla, String.valueOf(pagina));
        }
        JPanel[] navegacion = {null};
        for (int i = 0; i < botones.length; i++) {
            JToggleButton b = botones[i];
            b.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    pintarSeleccion(b);
                    b.scrollRectToVisible(new Rectangle(b.getSize()));
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    pintarSeleccion(b);
                }
            });
            Teclado.flechas(b, i, columnas, (actual, paso) -> {
                int destino = actual + paso;
                if (destino < 0 || destino >= botones.length) {
                    return;
                }
                if (destino / porPagina != actual / porPagina) {
                    int lado = paso < 0 ? 0 : 2;
                    ((AbstractButton) navegacion[0].getComponent(lado)).doClick(0);
                }
                botones[destino].requestFocusInWindow();
                botones[destino].doClick(0);
            });
        }
        botones[0].setSelected(true);
        alElegir.accept(0);

        JPanel bloque = new JPanel(new BorderLayout(0, 6));
        bloque.setOpaque(false);
        bloque.add(paginas, BorderLayout.CENTER);
        if (total > 1) {
            navegacion[0] = crearNavegacion(tarjetas, paginas, total);
            bloque.add(navegacion[0], BorderLayout.SOUTH);
        }
        return bloque;
    }

    private static JPanel crearNavegacion(CardLayout tarjetas, JPanel paginas, int total) {
        JButton anterior = new JButton("<");
        JButton siguiente = new JButton(">");
        JLabel indicador = etiqueta("1 / " + total);
        Estilo.boton(anterior, Estilo.MORADO);
        Estilo.boton(siguiente, Estilo.MORADO);
        anterior.setEnabled(false);

        int[] actual = {0};
        java.util.function.IntConsumer mover = cambio -> {
            actual[0] += cambio;
            tarjetas.show(paginas, String.valueOf(actual[0]));
            indicador.setText((actual[0] + 1) + " / " + total);
            anterior.setEnabled(actual[0] > 0);
            siguiente.setEnabled(actual[0] < total - 1);
        };
        anterior.addActionListener(e -> mover.accept(-1));
        siguiente.addActionListener(e -> mover.accept(1));

        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navegacion.setOpaque(false);
        navegacion.add(anterior);
        navegacion.add(indicador);
        navegacion.add(siguiente);
        return navegacion;
    }

    private static void pintarSeleccion(JToggleButton b) {
        boolean elegido = b.isSelected();
        b.setBackground(elegido ? Estilo.MORADO : Estilo.TARJETA);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(b.isFocusOwner() ? Estilo.CREMA
                        : elegido ? Estilo.ORO : Estilo.BORDE, 3),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
    }

    private void actualizarFicha() {
        ficha.setIcon(imagen(AVATARES[avatar], 64, 64));
        String texto = nombre.getText().strip();
        ficha.putClientProperty("html.disable", Boolean.TRUE);
        ficha.setText(texto.isEmpty() ? "¿Cómo te llamas?" : texto);
    }

    private ImageIcon imagen(String ruta, int ancho, int alto) {
        java.net.URL recurso = Objects.requireNonNull(getClass().getResource(ruta), ruta);
        return new ImageIcon(new ImageIcon(recurso).getImage()
                .getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
    }

    private void reproducirMuestra() {
        detenerMuestra();
        try (var entrada = AudioSystem.getAudioInputStream(new BufferedInputStream(
                Objects.requireNonNull(getClass().getResourceAsStream(CANCIONES[musica]))))) {
            muestra = AudioSystem.getClip();
            muestra.open(entrada);
            Clip actual = muestra;
            actual.addLineListener(evento -> {
                if (evento.getType() == LineEvent.Type.STOP) {
                    SwingUtilities.invokeLater(() -> {
                        if (muestra == actual) {
                            detenerMuestra();
                        }
                    });
                }
            });
            muestra.start();
            vista.atenuarMusica(true);
            escuchar.setSelected(true);
            escuchar.setText("■ Detener");
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                | RuntimeException e) {
            detenerMuestra();
            actualizarEstado("No se pudo reproducir la canción.");
        }
    }

    private void detenerMuestra() {
        if (muestra != null) {
            muestra.close();
            muestra = null;
            vista.atenuarMusica(false);
        }
        escuchar.setSelected(false);
        escuchar.setText("▶ Escuchar");
    }

    private static GridBagConstraints columna() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.insets = new Insets(4, 0, 4, 0);
        return c;
    }

    private static JLabel encabezado(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Estilo.ORO);
        l.setFont(Estilo.titulo(24));
        return l;
    }

    private static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Estilo.LAVANDA);
        l.setFont(Estilo.texto(Font.BOLD, 13));
        return l;
    }

    public void actualizarEstado(String mensaje) {
        estado.setText(mensaje == null || mensaje.isBlank() ? " " : mensaje);
    }

    private void enviar(boolean crearPartida) {
        try {
            int numeroPuerto = Integer.parseInt(puerto.getText().trim());
            if (numeroPuerto < 1 || numeroPuerto > 65535) {
                throw new NumberFormatException();
            }
            if (nombre.getText().isBlank() || host.getText().isBlank()) {
                throw new IllegalArgumentException("Escribe tu nombre y la IP del servidor.");
            }
            byte[] bytesAvatar;
            try (var stream = getClass().getResourceAsStream(AVATARES[avatar])) {
                if (stream == null) {
                    throw new IOException("No se encontró el avatar seleccionado.");
                }
                bytesAvatar = stream.readAllBytes();
            }
            detenerMuestra();
            if (crearPartida) {
                vista.crearPartida(host.getText().trim(), numeroPuerto, nombre.getText().trim(),
                        bytesAvatar, CANCIONES[musica], CAMPOS[campo]);
            } else {
                vista.solicitarUnion(host.getText().trim(), numeroPuerto, nombre.getText().trim(),
                        bytesAvatar);
            }
        } catch (NumberFormatException e) {
            mostrarError("El puerto debe ser un número entre 1 y 65535.");
        } catch (IllegalArgumentException | IOException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo continuar", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int ancho = fondo.getWidth(this);
        int alto = fondo.getHeight(this);
        if (ancho > 0 && alto > 0) {
            double escala = Math.max((double) getWidth() / ancho, (double) getHeight() / alto);
            int w = (int) Math.ceil(ancho * escala);
            int h = (int) Math.ceil(alto * escala);
            g.drawImage(fondo, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
        }
    }
}