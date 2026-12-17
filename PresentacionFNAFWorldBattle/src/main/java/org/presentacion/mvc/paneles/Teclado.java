package org.presentacion.mvc.paneles;

import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import javax.swing.*;
import javax.swing.text.JTextComponent;

/**
 * 
 * @author lagar
 */
public final class Teclado {
    private Teclado() {
    }
    public static void atajo(JComponent c, int tecla, int modificadores, Runnable accion) {
        KeyStroke k = KeyStroke.getKeyStroke(tecla, modificadores, modificadores == 0);
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(k, k);
        c.getActionMap().put(k, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                var foco = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                boolean escribiendo = foco instanceof JTextComponent t && t.isEditable();
                if (modificadores != 0 || !escribiendo) {
                    accion.run();
                }
            }
        });
    }

    static void enfocarAlMostrar(JComponent panel, JComponent destino) {
        destino.setFocusable(true);
        panel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && panel.isShowing()) {
                SwingUtilities.invokeLater(destino::requestFocusInWindow);
            }
        });
    }
    
    static void flechas(JComponent c, int indice, int columnas,
            java.util.function.BiConsumer<Integer, Integer> mover) {
        String[] teclas = {"LEFT", "RIGHT", "UP", "DOWN"};
        int[] pasos = {-1, 1, -columnas, columnas};
        for (int i = 0; i < 4; i++) {
            int paso = pasos[i];
            c.getInputMap().put(KeyStroke.getKeyStroke(teclas[i]), teclas[i]);
            c.getActionMap().put(teclas[i], new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    mover.accept(indice, paso);
                }
            });
        }
    }
}