/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.presentacion.mvc.paneles;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

/** Colores y componentes compartidos por los paneles. */
final class Estilo {
    static final Color NOCHE = new Color(18, 12, 30);
    static final Color PANEL = new Color(32, 23, 50);
    static final Color TARJETA = new Color(48, 36, 72);
    static final Color BORDE = new Color(92, 72, 128);
    static final Color ORO = new Color(255, 196, 61);
    static final Color ROJO = new Color(190, 48, 72);
    static final Color VERDE = new Color(38, 140, 96);
    static final Color MORADO = new Color(110, 72, 170);
    static final Color CREMA = new Color(250, 244, 232);
    static final Color LAVANDA = new Color(190, 176, 220);

    private Estilo() {
    }

    static Font titulo(float tam) {
        return new Font("Impact", Font.PLAIN, (int) tam);
    }

    static Font texto(int estilo, int tam) {
        return new Font("SansSerif", estilo, tam);
    }

    static void boton(AbstractButton b, Color color) {
        b.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ButtonModel m = b.getModel();
                Color base = !b.isEnabled() ? TARJETA : m.isPressed() ? color.darker()
                        : m.isRollover() ? color.brighter() : color;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 16, 16);
                if (b.isFocusOwner()) {
                    g2.setColor(CREMA);
                    g2.drawRoundRect(2, 2, c.getWidth() - 5, c.getHeight() - 5, 12, 12);
                }
                g2.dispose();
                super.paint(g, c);
            }
        });
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setRolloverEnabled(true);
        b.setForeground(color.equals(ORO) ? NOCHE : CREMA);
        b.setFont(texto(Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Tarjeta redondeada con una franja de piso de pizzeria arriba. */
    static JPanel tarjeta(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(32, 23, 50, 235));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.clipRect(12, 0, getWidth() - 24, 10);
                for (int x = 12; x < getWidth() - 12; x += 5) {
                    for (int y = 0; y < 10; y += 5) {
                        g2.setColor((x / 5 + y / 5) % 2 == 0 ? CREMA : NOCHE);
                        g2.fillRect(x, y, 5, 5);
                    }
                }
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    static void campo(JComponent c) {
        c.setFont(texto(Font.PLAIN, 14));
        c.setBackground(CREMA);
        c.setForeground(NOCHE);
        if (c instanceof JTextField) {
            c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE, 2),
                    BorderFactory.createEmptyBorder(6, 9, 6, 9)));
        }
    }

    static void pestanas(JTabbedPane t) {
        t.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int lugar, int i, int x, int y,
                    int w, int h, boolean activa) {
                g.setColor(activa ? ORO : TARJETA);
                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintContentBorder(Graphics g, int lugar, int i) {
            }
        });
        t.setOpaque(false);
        t.setFont(texto(Font.BOLD, 14));
        for (int i = 0; i < t.getTabCount(); i++) {
            t.setForegroundAt(i, i == t.getSelectedIndex() ? NOCHE : CREMA);
        }
    }
}