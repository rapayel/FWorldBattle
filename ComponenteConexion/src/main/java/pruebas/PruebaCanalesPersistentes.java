package pruebas;

import comunes.TipoEventoConexion;
import entrada.IReceptorExterno;
import entrada.Receptor;
import entrada.ServidorTCP;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import salida.DispatcherFactory;
import salida.IDispatcher;

public class PruebaCanalesPersistentes {
    public static void main(String[] args) throws Exception {
        ServidorTCP servidor = new ServidorTCP(0);
        Set<String> canalesServidor = ConcurrentHashMap.newKeySet();
        IReceptorExterno receptorExterno = contexto -> {
            if (contexto.getTipoEvento() != TipoEventoConexion.MENSAJE) {
                return;
            }
            canalesServidor.add(contexto.getCanalId());
            try {
                servidor.enviar(contexto.getCanalId(), contexto.getBytes());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
        servidor.addObserver(new Receptor(receptorExterno));

        CountDownLatch respuestas = new CountDownLatch(4);
        Set<String> mensajesEsperados = ConcurrentHashMap.newKeySet();
        mensajesEsperados.addAll(Set.of("A1", "A2", "B1", "B2"));
        try (IDispatcher clienteA = DispatcherFactory.crearDispatcher();
             IDispatcher clienteB = DispatcherFactory.crearDispatcher()) {
            ObserverRespuesta respuestaA = new ObserverRespuesta(respuestas, mensajesEsperados);
            ObserverRespuesta respuestaB = new ObserverRespuesta(respuestas, mensajesEsperados);
            clienteA.addObserver(respuestaA);
            clienteB.addObserver(respuestaB);

            servidor.iniciar();
            esperarPuerto(servidor);
            String canalA = clienteA.conectar("localhost", servidor.getPuertoLocal());
            String canalB = clienteB.conectar("localhost", servidor.getPuertoLocal());
            if (canalA.equals(canalB)) {
                throw new AssertionError("Cada cliente debe tener un canal propio.");
            }
            if (!canalA.equals(clienteA.conectar("localhost", servidor.getPuertoLocal()))) {
                throw new AssertionError("Conectar al mismo destino debe reutilizar el canal.");
            }

            clienteA.enviar(canalA, "A1".getBytes(StandardCharsets.UTF_8));
            clienteA.enviar(canalA, "A2".getBytes(StandardCharsets.UTF_8));
            clienteB.enviar(canalB, "B1".getBytes(StandardCharsets.UTF_8));
            clienteB.enviar(canalB, "B2".getBytes(StandardCharsets.UTF_8));

            if (!respuestas.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("No llegaron todos los mensajes de respuesta.");
            }
            if (!mensajesEsperados.isEmpty()) {
                throw new AssertionError("Se recibieron mensajes incorrectos: " + mensajesEsperados);
            }
            if (canalesServidor.size() != 2) {
                throw new AssertionError("El servidor no mantuvo un canal por cliente.");
            }
        } finally {
            servidor.detener();
        }

        System.out.println("Canales TCP persistentes: prueba exitosa.");
    }

    private static void esperarPuerto(ServidorTCP servidor) throws InterruptedException {
        long limite = System.currentTimeMillis() + 5000;
        while (servidor.getPuertoLocal() == 0 && System.currentTimeMillis() < limite) {
            Thread.sleep(10);
        }
        if (servidor.getPuertoLocal() == 0) {
            throw new AssertionError("El servidor no abrió un puerto local.");
        }
    }

    private static final class ObserverRespuesta implements comunes.Observer {
        private final CountDownLatch respuestas;
        private final Set<String> mensajesEsperados;

        private ObserverRespuesta(CountDownLatch respuestas, Set<String> mensajesEsperados) {
            this.respuestas = respuestas;
            this.mensajesEsperados = mensajesEsperados;
        }

        @Override
        public void update(comunes.ContextoConexion contexto) {
            if (contexto.getTipoEvento() == TipoEventoConexion.MENSAJE) {
                String mensaje = new String(contexto.getBytes(), StandardCharsets.UTF_8);
                if (!mensajesEsperados.remove(mensaje)) {
                    throw new AssertionError("Respuesta inesperada: " + mensaje);
                }
                respuestas.countDown();
            }
        }
    }
}
