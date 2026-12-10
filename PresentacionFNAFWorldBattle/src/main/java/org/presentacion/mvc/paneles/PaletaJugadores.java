package org.presentacion.mvc.paneles;

import java.awt.Color;

final class PaletaJugadores {
    private static final Color[] COLORES = {
        new Color(231, 76, 60),
        new Color(52, 152, 219),
        new Color(46, 204, 113),
        new Color(241, 196, 15)
    };

    private static final String[] NOMBRES = {
        "Rojo", "Azul", "Verde", "Amarillo"
    };

    private PaletaJugadores() {
    }

    static Color color(int indice) {
        return COLORES[Math.floorMod(indice, COLORES.length)];
    }

    static String nombre(int indice) {
        return NOMBRES[Math.floorMod(indice, NOMBRES.length)];
    }
}
