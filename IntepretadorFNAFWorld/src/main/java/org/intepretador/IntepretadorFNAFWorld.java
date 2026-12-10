package org.intepretador;

import javax.swing.SwingUtilities;
import org.fnafworld.sonido.AudioManager;
import org.presentacion.mvc.ControladorJuego;
import org.presentacion.mvc.ModeloJuego;
import org.presentacion.mvc.VistaJuego;

public final class IntepretadorFNAFWorld {
    private IntepretadorFNAFWorld() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ModeloJuego modelo = new ModeloJuego();
            InterpretadorJuego interpretador = new InterpretadorJuego(modelo);
            ControladorJuego controlador = new ControladorJuego(modelo, interpretador);
            VistaJuego vista = new VistaJuego(controlador, new AudioManager());
            modelo.agregarObservador(vista);
            vista.mostrar();
        });
    }
}
