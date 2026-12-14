/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.presentacion.mvc.paneles;

import java.awt.*;
import javax.swing.JToggleButton;

/**
 * 
 * @author lagar
 */
public final class BotonMusica extends JToggleButton {
    public BotonMusica() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(getWidth() / 44.0, getHeight() / 44.0);
        if (!isEnabled()) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        }
        g.setColor(isEnabled() && getModel().isRollover() ? Estilo.MORADO : Estilo.PANEL);
        g.fillOval(1, 1, 42, 42);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(isFocusOwner() ? Estilo.CREMA : Estilo.ORO);
        g.drawOval(1, 1, 42, 42);
        g.fillPolygon(new int[] {11, 16, 23, 23, 16, 11}, new int[] {18, 18, 12, 32, 26, 26}, 6);
        if (isSelected() || !isEnabled()) {
            g.setColor(Estilo.ROJO.brighter());
            g.drawLine(27, 18, 35, 26);
            g.drawLine(35, 18, 27, 26);
        } else {
            g.drawArc(20, 16, 10, 12, -60, 120);
            g.drawArc(20, 11, 16, 22, -60, 120);
        }
        g.dispose();
    }
}