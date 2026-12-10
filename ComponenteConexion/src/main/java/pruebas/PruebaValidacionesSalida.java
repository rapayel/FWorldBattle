package pruebas;

import salida.DispatcherFactory;
import salida.IDispatcher;

public class PruebaValidacionesSalida {
    public static void main(String[] args) throws Exception {
        try (IDispatcher dispatcher = DispatcherFactory.crearDispatcher()) {
            esperarIllegalArgument(() -> dispatcher.dispatch("", 5000, "Hola".getBytes()));
            esperarIllegalArgument(() -> dispatcher.dispatch("localhost", -1, "Hola".getBytes()));
            esperarIllegalArgument(() -> dispatcher.dispatch("localhost", 5000, null));
            esperarIllegalArgument(() -> dispatcher.dispatch("localhost", 5000, new byte[0]));
        }
        System.out.println("[PRUEBA] Prueba de validaciones finalizada.");
    }

    private static void esperarIllegalArgument(Operacion operacion) throws Exception {
        try {
            operacion.ejecutar();
            throw new AssertionError("Se esperaba IllegalArgumentException.");
        } catch (IllegalArgumentException esperado) {
            System.out.println("[PRUEBA] Entrada invalida rechazada.");
        }
    }

    @FunctionalInterface
    private interface Operacion {
        void ejecutar() throws Exception;
    }
}
