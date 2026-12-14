/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comunes;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Canal virtual bidireccional sobre UDP asociado a un destino remoto específico.
 */
public final class CanalUDP implements AutoCloseable {
    public static final int TAMANO_MAXIMO_MENSAJE = 65507;

    private final String canalId;
    private final DatagramSocket socket;
    private final boolean propietarioSocket;
    private final InetSocketAddress destinoRemoto;
    private final Consumer<ContextoConexion> receptor;
    private final AtomicBoolean abierto = new AtomicBoolean(true);
    private final AtomicBoolean iniciado = new AtomicBoolean();
    private final String hostRemoto;
    private final int puertoRemoto;
    private volatile long ultimaActividadMs;

    public CanalUDP(
            DatagramSocket socket,
            boolean propietarioSocket,
            InetSocketAddress destinoRemoto,
            Consumer<ContextoConexion> receptor) {
        this(UUID.randomUUID().toString(), socket, propietarioSocket, destinoRemoto, receptor);
    }

    public CanalUDP(
            String canalId,
            DatagramSocket socket,
            boolean propietarioSocket,
            InetSocketAddress destinoRemoto,
            Consumer<ContextoConexion> receptor) {
        if (canalId == null || canalId.isBlank()) {
            throw new IllegalArgumentException("El id del canal no puede estar vacio.");
        }
        if (socket == null || destinoRemoto == null || receptor == null) {
            throw new IllegalArgumentException("El socket, el destino y el receptor son obligatorios.");
        }

        this.canalId = canalId;
        this.socket = socket;
        this.propietarioSocket = propietarioSocket;
        this.destinoRemoto = destinoRemoto;
        this.receptor = receptor;
        this.hostRemoto = destinoRemoto.getAddress().getHostAddress();
        this.puertoRemoto = destinoRemoto.getPort();
        this.ultimaActividadMs = System.currentTimeMillis();
    }

    public String getCanalId() {
        return canalId;
    }

    public InetSocketAddress getDestinoRemoto() {
        return destinoRemoto;
    }

    public long getUltimaActividadMs() {
        return ultimaActividadMs;
    }

    public boolean estaAbierto() {
        return abierto.get() && !socket.isClosed();
    }

    /**
     * Inicia el canal. Si es propietario del socket (lado cliente), arranca su propio hilo lector.
     * Si comparte socket (lado servidor), solo emite el evento CONECTADO.
     */
    public void iniciar() {
        if (!iniciado.compareAndSet(false, true)) {
            return;
        }
        notificar(TipoEventoConexion.CONECTADO, null, null);

        if (propietarioSocket) {
            Thread lector = new Thread(this::leerDatagramas, "CanalUDP-" + canalId);
            lector.setDaemon(true);
            lector.start();
        }
    }

    public void enviar(byte[] bytes) throws IOException {
        validarMensaje(bytes);
        if (!estaAbierto()) {
            throw new IOException("El canal UDP esta cerrado.");
        }
        try {
            DatagramPacket paquete = new DatagramPacket(bytes, bytes.length, destinoRemoto);
            socket.send(paquete);
            ultimaActividadMs = System.currentTimeMillis();
        } catch (IOException e) {
            finalizar("Error al enviar datagrama UDP: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Entrega un datagrama recibido externamente (usado por ServidorUDP al desmultiplexar).
     */
    public void entregarDatagrama(byte[] datos) {
        if (!estaAbierto() || datos == null || datos.length == 0) {
            return;
        }
        ultimaActividadMs = System.currentTimeMillis();
        notificar(TipoEventoConexion.MENSAJE, datos, null);
    }

    public void cerrarPorMotivo(String motivo) {
        finalizar(motivo);
    }

    @Override
    public void close() {
        finalizar("Canal UDP cerrado localmente.");
    }

    private void leerDatagramas() {
        String motivo = "Canal UDP finalizado.";
        byte[] buffer = new byte[TAMANO_MAXIMO_MENSAJE];
        try {
            while (estaAbierto()) {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                SocketAddress remitente = paquete.getSocketAddress();
                if (!destinoRemoto.equals(remitente)) {
                    continue; // Ignora paquetes que no provengan del destino enlazado
                }

                int longitud = paquete.getLength();
                if (longitud > 0) {
                    byte[] mensaje = new byte[longitud];
                    System.arraycopy(paquete.getData(), paquete.getOffset(), mensaje, 0, longitud);
                    ultimaActividadMs = System.currentTimeMillis();
                    notificar(TipoEventoConexion.MENSAJE, mensaje, null);
                }
            }
        } catch (IOException e) {
            if (abierto.get()) {
                motivo = "Error al recibir datagrama UDP: " + e.getMessage();
            }
        } finally {
            finalizar(motivo);
        }
    }

    private void finalizar(String motivo) {
        if (!abierto.compareAndSet(true, false)) {
            return;
        }
        try {
            if (propietarioSocket && !socket.isClosed()) {
                socket.close();
            }
        } finally {
            notificar(TipoEventoConexion.DESCONECTADO, null, motivo);
        }
    }

    private void notificar(TipoEventoConexion tipo, byte[] bytes, String motivo) {
        receptor.accept(new ContextoConexion(
                canalId,
                hostRemoto,
                puertoRemoto,
                tipo,
                bytes,
                motivo
        ));
    }

    public static void validarMensaje(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("El datagrama UDP no puede estar vacio.");
        }
        if (bytes.length > TAMANO_MAXIMO_MENSAJE) {
            throw new IllegalArgumentException("El mensaje excede el limite UDP de "
                    + TAMANO_MAXIMO_MENSAJE + " bytes.");
        }
    }
}