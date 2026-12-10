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

public class PruebaConexionIntegral {
    public static void main(String[] args) throws Exception {
        ServidorTCP servidor = new ServidorTCP(5000);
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

        CountDownLatch respuestaRecibida = new CountDownLatch(1);
        try (IDispatcher dispatcher = DispatcherFactory.crearDispatcher()) {
            dispatcher.addObserver(contexto -> {
                if (contexto.getTipoEvento() == TipoEventoConexion.MENSAJE) {
                    System.out.println("[PRUEBA] Respuesta: " + new String(contexto.getBytes()));
                    respuestaRecibida.countDown();
                }
            });

            servidor.iniciar();
            Thread.sleep(150);
            String canalId = dispatcher.conectar("localhost", servidor.getPuertoLocal());
            dispatcher.enviar(canalId, "Hola desde el canal persistente".getBytes());
            if (!respuestaRecibida.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("No se recibió la respuesta del servidor.");
            }
        } finally {
            servidor.detener();
        }
        System.out.println("[PRUEBA] Prueba integral finalizada.");
    }
}
