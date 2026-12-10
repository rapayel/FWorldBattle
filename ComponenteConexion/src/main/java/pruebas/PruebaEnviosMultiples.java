package pruebas;

import comunes.TipoEventoConexion;
import entrada.IReceptorExterno;
import entrada.Receptor;
import entrada.ServidorTCP;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import salida.DispatcherFactory;
import salida.IDispatcher;

public class PruebaEnviosMultiples {
    public static void main(String[] args) throws Exception {
        ServidorTCP servidor = new ServidorTCP(5001);
        IReceptorExterno receptorExterno = contexto -> {
            if (contexto.getTipoEvento() == TipoEventoConexion.MENSAJE) {
                try {
                    servidor.enviar(contexto.getCanalId(), contexto.getBytes());
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        };
        servidor.addObserver(new Receptor(receptorExterno));

        CountDownLatch respuestas = new CountDownLatch(3);
        try (IDispatcher dispatcher = DispatcherFactory.crearDispatcher()) {
            dispatcher.addObserver(contexto -> {
                if (contexto.getTipoEvento() == TipoEventoConexion.MENSAJE) {
                    System.out.println("[PRUEBA] " + new String(contexto.getBytes()));
                    respuestas.countDown();
                }
            });

            servidor.iniciar();
            Thread.sleep(150);
            String canalId = dispatcher.conectar("localhost", servidor.getPuertoLocal());
            dispatcher.enviar(canalId, "Mensaje 1".getBytes());
            dispatcher.enviar(canalId, "Mensaje 2".getBytes());
            dispatcher.enviar(canalId, "Mensaje 3".getBytes());
            if (!respuestas.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("No se recibieron todas las respuestas.");
            }
        } finally {
            servidor.detener();
        }
        System.out.println("[PRUEBA] Prueba de envíos múltiples finalizada.");
    }
}
