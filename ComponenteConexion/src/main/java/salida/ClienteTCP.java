package salida;

import comunes.CanalTCP;
import comunes.ContextoConexion;
import comunes.Observer;
import comunes.Subject;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Cliente TCP con un canal persistente bidireccional.
 */
public class ClienteTCP implements Subject, AutoCloseable {
    private static final int TIEMPO_ESPERA_CONEXION_MS = 10000;

    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private volatile CanalTCP canal;
    private volatile String host;
    private volatile int puerto;
    private volatile ContextoConexion contextoActual;

    public synchronized String conectar(String host, int puerto) throws IOException {
        validarDestino(host, puerto);
        if (canal != null && canal.estaAbierto()) {
            if (this.host.equals(host) && this.puerto == puerto) {
                return canal.getCanalId();
            }
            throw new IllegalStateException("El cliente ya mantiene un canal con otro destino.");
        }

        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, puerto), TIEMPO_ESPERA_CONEXION_MS);
            CanalTCP nuevoCanal = new CanalTCP(UUID.randomUUID().toString(), socket, this::publicar);
            this.host = host;
            this.puerto = puerto;
            this.canal = nuevoCanal;
            nuevoCanal.iniciar();
            return nuevoCanal.getCanalId();
        } catch (IOException | RuntimeException e) {
            try {
                socket.close();
            } catch (IOException errorCierre) {
                e.addSuppressed(errorCierre);
            }
            throw e;
        }
    }

    public void enviar(byte[] bytes) throws IOException {
        CanalTCP canalActual = canal;
        if (canalActual == null || !canalActual.estaAbierto()) {
            throw new IOException("El cliente no tiene un canal TCP conectado.");
        }
        canalActual.enviar(bytes);
    }

    public String getCanalId() {
        CanalTCP canalActual = canal;
        return canalActual != null && canalActual.estaAbierto() ? canalActual.getCanalId() : null;
    }

    public boolean estaConectado() {
        CanalTCP canalActual = canal;
        return canalActual != null && canalActual.estaAbierto();
    }

    public void desconectar() throws IOException {
        CanalTCP canalActual = canal;
        if (canalActual != null) {
            canalActual.close();
        }
    }

    @Override
    public void close() throws IOException {
        desconectar();
    }

    @Override
    public void addObserver(Observer observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        ContextoConexion contexto = contextoActual;
        if (contexto != null) {
            publicar(contexto);
        }
    }

    private void publicar(ContextoConexion contexto) {
        contextoActual = contexto;
        for (Observer observer : observers) {
            try {
                observer.update(contexto);
            } catch (RuntimeException e) {
                System.err.println("[ClienteTCP] Error en observador: " + e.getMessage());
            }
        }
    }

    private static void validarDestino(String host, int puerto) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("El host no puede estar vacio.");
        }
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
        }
    }
}
