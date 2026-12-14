/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entrada;

import comunes.CanalUDP;
import comunes.ContextoConexion;
import comunes.ICanalEmisor;
import comunes.Observer;
import comunes.Subject;
import comunes.TipoEventoConexion;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Servidor UDP que desmultiplexa datagramas entrantes en canales virtuales por cliente remoto.
 */
public class ServidorUDP implements IServidor, Runnable {
    private static final long TIMEOUT_INACTIVIDAD_MS = 60_000L; // 1 minuto sin actividad cierra el canal virtual

    private final int puerto;
    private final Map<String, CanalUDP> canalesPorId = new ConcurrentHashMap<>();
    private final Map<InetSocketAddress, CanalUDP> canalesPorDireccion = new ConcurrentHashMap<>();
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private final AtomicBoolean activo = new AtomicBoolean();
    private volatile ContextoConexion contextoActual;
    private volatile Thread hilo;
    private volatile DatagramSocket datagramSocket;
    private volatile ScheduledExecutorService limpiadorInactivos;
    private volatile int puertoLocal;

    public ServidorUDP(int puerto) {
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
        DatagramSocket socket = new DatagramSocket(null);
        try {
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(puerto));
        } catch (IOException e) {
            activo.set(false);
            socket.close();
            throw e;
        }

        datagramSocket = socket;
        puertoLocal = socket.getLocalPort();

        limpiadorInactivos = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ServidorUDP-Limpiador");
            t.setDaemon(true);
            return t;
        });
        limpiadorInactivos.scheduleAtFixedRate(
                this::limpiarCanalesInactivos,
                TIMEOUT_INACTIVIDAD_MS / 2,
                TIMEOUT_INACTIVIDAD_MS / 2,
                TimeUnit.MILLISECONDS
        );

        hilo = new Thread(this, "ServidorUDP-Receptor");
        hilo.setDaemon(true);
        hilo.start();
    }

    public synchronized void detener() {
        activo.set(false);
        if (limpiadorInactivos != null) {
            limpiadorInactivos.shutdownNow();
            limpiadorInactivos = null;
        }
        DatagramSocket socket = datagramSocket;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        cerrarCanalesActivos();
        Thread receptor = hilo;
        if (receptor != null) {
            receptor.interrupt();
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
        return new ArrayList<>(canalesPorId.keySet());
    }

    public boolean estaConectado(String canalId) {
        CanalUDP canal = canalesPorId.get(canalId);
        return canal != null && canal.estaAbierto();
    }

    @Override
    public void enviar(String canalId, byte[] bytes) throws IOException {
        CanalUDP canal = canalesPorId.get(canalId);
        if (canal == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        canal.enviar(bytes);
    }

    public void desconectar(String canalId) {
        CanalUDP canal = canalesPorId.get(canalId);
        if (canal == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        canal.close();
    }

    @Override
    public void run() {
        System.out.println("[ServidorUDP] Receptor iniciado en puerto " + puertoLocal);
        DatagramSocket socket = datagramSocket;
        if (socket == null) {
            activo.set(false);
            return;
        }

        byte[] buffer = new byte[CanalUDP.TAMANO_MAXIMO_MENSAJE];
        try {
            while (activo.get()) {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(paquete);
                } catch (SocketException e) {
                    if (activo.get()) {
                        System.err.println("[ServidorUDP] Error de socket: " + e.getMessage());
                    }
                    continue;
                }

                SocketAddress remitenteRaw = paquete.getSocketAddress();
                if (!(remitenteRaw instanceof InetSocketAddress remitente)) {
                    continue;
                }

                int longitud = paquete.getLength();
                if (longitud <= 0) {
                    continue;
                }

                byte[] datos = new byte[longitud];
                System.arraycopy(paquete.getData(), paquete.getOffset(), datos, 0, longitud);

                CanalUDP canal = obtenerORegistrarCanal(socket, remitente);
                canal.entregarDatagrama(datos);
            }
        } catch (IOException e) {
            if (activo.get()) {
                System.err.println("[ServidorUDP] Error inesperado en bucle receptor: " + e.getMessage());
            }
        } finally {
            activo.set(false);
            datagramSocket = null;
            if (!socket.isClosed()) {
                socket.close();
            }
            cerrarCanalesActivos();
            System.out.println("[ServidorUDP] Servidor detenido.");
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

    private CanalUDP obtenerORegistrarCanal(DatagramSocket socket, InetSocketAddress remitente) {
        CanalUDP existente = canalesPorDireccion.get(remitente);
        if (existente != null && existente.estaAbierto()) {
            return existente;
        }

        synchronized (this) {
            existente = canalesPorDireccion.get(remitente);
            if (existente != null && existente.estaAbierto()) {
                return existente;
            }

            String canalId = UUID.randomUUID().toString();
            CanalUDP nuevo = new CanalUDP(canalId, socket, false, remitente, this::recibirEventoCanal);
            canalesPorId.put(canalId, nuevo);
            canalesPorDireccion.put(remitente, nuevo);
            nuevo.iniciar();
            return nuevo;
        }
    }

    private void recibirEventoCanal(ContextoConexion contexto) {
        if (contexto.getTipoEvento() == TipoEventoConexion.DESCONECTADO) {
            CanalUDP removido = canalesPorId.remove(contexto.getCanalId());
            if (removido != null) {
                canalesPorDireccion.remove(removido.getDestinoRemoto(), removido);
            }
        }
        publicar(contexto);
    }

    private void publicar(ContextoConexion contexto) {
        contextoActual = contexto;
        for (Observer observer : observers) {
            try {
                observer.update(contexto);
            } catch (RuntimeException e) {
                System.err.println("[ServidorUDP] Error en observador: " + e.getMessage());
            }
        }
    }

    private void limpiarCanalesInactivos() {
        long ahora = System.currentTimeMillis();
        for (CanalUDP canal : canalesPorId.values()) {
            if (ahora - canal.getUltimaActividadMs() > TIMEOUT_INACTIVIDAD_MS) {
                canal.cerrarPorMotivo("Canal UDP cerrado por inactividad.");
            }
        }
    }

    private void cerrarCanalesActivos() {
        for (CanalUDP canal : canalesPorId.values()) {
            canal.close();
        }
        canalesPorId.clear();
        canalesPorDireccion.clear();
    }
}