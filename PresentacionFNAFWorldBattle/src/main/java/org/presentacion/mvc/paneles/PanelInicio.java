package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Image;
import java.io.IOException;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.ListCellRenderer;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ImageIcon;
import org.presentacion.mvc.VistaJuego;

public final class PanelInicio extends JPanel {
    private static final String[] AVATARES = {
        "/avatars/gatomojado.jpg",
        "/avatars/mondongo.jpg",
        "/avatars/oruga.jpg",
        "/avatars/pabloncho.jpg"
    };
    private static final String[] CANCIONES = {
        "/musica/BattleAdventure.wav",
        "/musica/BattleSnowpier.wav",
        "/musica/BossBattle.wav",
        "/musica/BossStoneCold.wav"
    };
    private static final String[] CAMPOS = {
        "/escenarios/valle.png",
        "/escenarios/Backgrounds.png"
    };

    private final VistaJuego vista;
    private final JTextField nombre = new JTextField("Jugador", 18);
    private final JTextField host = new JTextField("localhost", 18);
    private final JTextField puerto = new JTextField("5000", 18);
    private final JComboBox<String> avatar = new JComboBox<>(AVATARES);
    private final JComboBox<String> musica = new JComboBox<>(CANCIONES);
    private final JComboBox<String> campo = new JComboBox<>(CAMPOS);
    private final JLabel estado = new JLabel(" ");
    private final Image fondo;

    public PanelInicio(VistaJuego vista) {
        this.vista = vista;
        this.fondo = new ImageIcon(Objects.requireNonNull(
                getClass().getResource("/extras/fondotitulo.png"))).getImage();
        setLayout(new GridBagLayout());

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(new Color(10, 15, 25, 225));
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(20, 180, 240)),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7);
        avatar.setRenderer(crearRenderizadorAvatar());
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        JLabel titulo = new JLabel("FNAF WORLD BATTLE", JLabel.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        formulario.add(titulo, c);
        c.gridwidth = 1;

        agregarCampo(formulario, c, "Nombre", nombre);
        agregarCampo(formulario, c, "Servidor", host);
        agregarCampo(formulario, c, "Puerto", puerto);
        agregarCampo(formulario, c, "Avatar", avatar);
        agregarCampo(formulario, c, "Musica de partida", musica);
        agregarCampo(formulario, c, "Campo", campo);

        JButton crear = boton("Crear partida");
        JButton unirse = boton("Solicitar unirse");
        c.gridx = 0;
        c.gridy++;
        formulario.add(crear, c);
        c.gridx = 1;
        formulario.add(unirse, c);
        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        estado.setForeground(Color.WHITE);
        estado.setHorizontalAlignment(JLabel.CENTER);
        formulario.add(estado, c);

        add(formulario);
        crear.addActionListener(e -> enviar(true));
        unirse.addActionListener(e -> enviar(false));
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
                throw new IllegalArgumentException("Escribe tu nombre y el host del servidor.");
            }
            String rutaAvatar = (String) avatar.getSelectedItem();
            byte[] bytesAvatar;
            try (var stream = getClass().getResourceAsStream(rutaAvatar)) {
                if (stream == null) {
                    throw new IOException("No se encontro el avatar seleccionado.");
                }
                bytesAvatar = stream.readAllBytes();
            }
            if (crearPartida) {
                vista.crearPartida(host.getText().trim(), numeroPuerto, nombre.getText().trim(),
                        bytesAvatar, (String) musica.getSelectedItem(), (String) campo.getSelectedItem());
            } else {
                vista.solicitarUnion(host.getText().trim(), numeroPuerto, nombre.getText().trim(), bytesAvatar);
            }
        } catch (NumberFormatException e) {
            mostrarError("El puerto debe ser un numero entre 1 y 65535.");
        } catch (IllegalArgumentException | IOException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo continuar", JOptionPane.ERROR_MESSAGE);
    }

    private JButton boton(String texto) {
        JButton boton = new JButton(texto);
        boton.setForeground(Color.WHITE);
        boton.setBackground(new Color(20, 90, 150));
        boton.setFocusPainted(false);
        return boton;
    }

    private static void agregarCampo(JPanel panel, GridBagConstraints c, String texto,
            java.awt.Component componente) {
        c.gridy++;
        c.gridx = 0;
        c.weightx = 0;
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Color.WHITE);
        panel.add(etiqueta, c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(componente, c);
        c.weightx = 0;
    }

    private ListCellRenderer<? super String> crearRenderizadorAvatar() {
        return (lista, ruta, indice, seleccionado, foco) -> {
            String nombre = ruta.substring(ruta.lastIndexOf('/') + 1);
            JLabel etiqueta = new JLabel(nombre, JLabel.LEFT);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(seleccionado ? new Color(40, 100, 145) : Color.WHITE);
            java.net.URL recurso = getClass().getResource(ruta);
            if (recurso != null) {
                etiqueta.setIcon(new ImageIcon(new ImageIcon(recurso).getImage()
                        .getScaledInstance(42, 42, Image.SCALE_SMOOTH)));
            }
            return etiqueta;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        g2.dispose();
    }
}
