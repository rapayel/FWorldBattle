package entrada;

import comunes.CanalTCP;
import comunes.ContextoConexion;
import comunes.ICanalEmisor;
import comunes.Observer;
import comunes.Subject;
import comunes.TipoEventoConexion;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Servidor TCP que mantiene una conexión bidireccional por canal.
 */
public class ServidorTCP implements Subject, ICanalEmisor, Runnable, AutoCloseable {
    private final int puerto;
    private final Map<String, CanalTCP> canales = new ConcurrentHashMap<>();
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private final AtomicBoolean activo = new AtomicBoolean();
    private volatile ContextoConexion contextoActual;
    private volatile Thread hilo;
    private volatile ServerSocket serverSocket;
    private volatile int puertoLocal;

    public ServidorTCP(int puerto) {
        if (puerto < 0 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 0 y 65535.");
        }
        this.puerto = puerto;
        this.puertoLocal = puerto;
    }

    public synchronized void iniciar() throws IOException {
        if (!activo.compareAndSet(false, true)) {
            return;
        }
        ServerSocket servidor = new ServerSocket();
        try {
            servidor.setReuseAddress(true);
            servidor.bind(new InetSocketAddress(puerto));
        } catch (IOException e) {
            activo.set(false);
            try {
                servidor.close();
            } catch (IOException errorCierre) {
                e.addSuppressed(errorCierre);
            }
            throw e;
        }
        serverSocket = servidor;
        puertoLocal = servidor.getLocalPort();
        hilo = new Thread(this, "ServidorTCP-Aceptador");
        hilo.setDaemon(true);
        hilo.start();
    }

    public synchronized void detener() {
        activo.set(false);
        ServerSocket servidor = serverSocket;
        if (servidor != null) {
            try {
                servidor.close();
            } catch (IOException e) {
                System.err.println("[ServidorTCP] Error al cerrar servidor: " + e.getMessage());
            }
        }

        for (CanalTCP canal : canales.values()) {
            try {
                canal.close();
            } catch (IOException e) {
                System.err.println("[ServidorTCP] Error al cerrar canal: " + e.getMessage());
            }
        }
        Thread aceptador = hilo;
        if (aceptador != null) {
            aceptador.interrupt();
        }
    }

    @Override
    public void close() {
        detener();
    }

    public int getPuertoLocal() {
        return puertoLocal;
    }

    public List<String> getCanalesActivos() {
        return new ArrayList<>(canales.keySet());
    }

    public boolean estaConectado(String canalId) {
        CanalTCP canal = canales.get(canalId);
        return canal != null && canal.estaAbierto();
    }

    @Override
    public void enviar(String canalId, byte[] bytes) throws IOException {
        CanalTCP canal = canales.get(canalId);
        if (canal == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        canal.enviar(bytes);
    }

    public void desconectar(String canalId) throws IOException {
        CanalTCP canal = canales.get(canalId);
        if (canal == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        canal.close();
    }

    @Override
    public void run() {
        System.out.println("[ServidorTCP] Aceptador iniciado.");
        ServerSocket socketServidor = serverSocket;
        if (socketServidor == null) {
            activo.set(false);
            return;
        }
        try {
            System.out.println("[ServidorTCP] Escuchando en puerto " + puertoLocal);

            while (activo.get()) {
                Socket socketCliente;
                try {
                    socketCliente = socketServidor.accept();
                } catch (SocketException e) {
                    if (activo.get()) {
                        System.err.println("[ServidorTCP] Error de socket: " + e.getMessage());
                    }
                    continue;
                }
                try {
                    registrarCanal(socketCliente);
                } catch (IOException | RuntimeException e) {
                    System.err.println("[ServidorTCP] No se pudo aceptar el canal: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            if (activo.get()) {
                System.err.println("[ServidorTCP] No se pudo iniciar o mantener el servidor: "
                        + e.getMessage());
            }
        } finally {
            activo.set(false);
            serverSocket = null;
            try {
                socketServidor.close();
            } catch (IOException e) {
                System.err.println("[ServidorTCP] Error al liberar el puerto: " + e.getMessage());
            }
            cerrarCanalesActivos();
            System.out.println("[ServidorTCP] Servidor detenido.");
        }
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

    private void registrarCanal(Socket socket) throws IOException {
        String canalId = UUID.randomUUID().toString();
        CanalTCP canal;
        try {
            canal = new CanalTCP(canalId, socket, this::recibirEventoCanal);
        } catch (IOException | RuntimeException e) {
            try {
                socket.close();
            } catch (IOException errorCierre) {
                e.addSuppressed(errorCierre);
            }
            throw e;
        }
        canales.put(canalId, canal);
        canal.iniciar();
    }

    private void recibirEventoCanal(ContextoConexion contexto) {
        if (contexto.getTipoEvento() == TipoEventoConexion.DESCONECTADO) {
            canales.remove(contexto.getCanalId());
        }
        publicar(contexto);
    }

    private void publicar(ContextoConexion contexto) {
        contextoActual = contexto;
        for (Observer observer : observers) {
            try {
                observer.update(contexto);
            } catch (RuntimeException e) {
                System.err.println("[ServidorTCP] Error en observador: " + e.getMessage());
            }
        }
    }

    private void cerrarCanalesActivos() {
        for (CanalTCP canal : canales.values()) {
            try {
                canal.close();
            } catch (IOException e) {
                System.err.println("[ServidorTCP] Error al cerrar canal: " + e.getMessage());
            }
        }
        canales.clear();
    }
}
