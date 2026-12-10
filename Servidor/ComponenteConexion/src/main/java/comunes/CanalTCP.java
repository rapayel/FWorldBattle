package comunes;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Conexión TCP bidireccional con mensajes enmarcados por longitud.
 */
public final class CanalTCP implements AutoCloseable {
    public static final int TAMANO_MAXIMO_MENSAJE = 16 * 1024 * 1024;

    private final String canalId;
    private final Socket socket;
    private final DataInputStream entrada;
    private final DataOutputStream salida;
    private final Consumer<ContextoConexion> receptor;
    private final AtomicBoolean abierto = new AtomicBoolean(true);
    private final AtomicBoolean iniciado = new AtomicBoolean();
    private final String hostRemoto;
    private final int puertoRemoto;

    public CanalTCP(Socket socket, Consumer<ContextoConexion> receptor) throws IOException {
        this(UUID.randomUUID().toString(), socket, receptor);
    }

    public CanalTCP(String canalId, Socket socket, Consumer<ContextoConexion> receptor) throws IOException {
        if (canalId == null || canalId.isBlank()) {
            throw new IllegalArgumentException("El id del canal no puede estar vacio.");
        }
        if (socket == null || receptor == null) {
            throw new IllegalArgumentException("El socket y el receptor del canal son obligatorios.");
        }

        this.canalId = canalId;
        this.socket = socket;
        this.receptor = receptor;
        this.hostRemoto = socket.getInetAddress().getHostAddress();
        this.puertoRemoto = socket.getPort();
        this.entrada = new DataInputStream(socket.getInputStream());
        this.salida = new DataOutputStream(socket.getOutputStream());
        this.socket.setTcpNoDelay(true);
    }

    public String getCanalId() {
        return canalId;
    }

    public boolean estaAbierto() {
        return abierto.get();
    }

    public void iniciar() {
        if (!iniciado.compareAndSet(false, true)) {
            return;
        }
        notificar(TipoEventoConexion.CONECTADO, null, null);
        Thread lector = new Thread(this::leerMensajes, "CanalTCP-" + canalId);
        lector.setDaemon(true);
        lector.start();
    }

    public void enviar(byte[] bytes) throws IOException {
        validarMensaje(bytes);
        try {
            synchronized (salida) {
                if (!abierto.get()) {
                    throw new IOException("El canal TCP esta cerrado.");
                }
                salida.writeInt(bytes.length);
                salida.write(bytes);
                salida.flush();
            }
        } catch (IOException e) {
            finalizar("Error al enviar por el canal: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void close() throws IOException {
        finalizar("Canal cerrado localmente.");
    }

    private void leerMensajes() {
        String motivo = "El extremo remoto cerro el canal.";
        try {
            while (abierto.get()) {
                int longitud;
                try {
                    longitud = entrada.readInt();
                } catch (EOFException e) {
                    break;
                }
                if (longitud < 1 || longitud > TAMANO_MAXIMO_MENSAJE) {
                    motivo = "Longitud de mensaje invalida: " + longitud;
                    break;
                }

                byte[] mensaje = new byte[longitud];
                entrada.readFully(mensaje);
                notificar(TipoEventoConexion.MENSAJE, mensaje, null);
            }
        } catch (IOException e) {
            if (abierto.get()) {
                motivo = "Error al recibir por el canal: " + e.getMessage();
            }
        } finally {
            try {
                finalizar(motivo);
            } catch (IOException e) {
                System.err.println("[CanalTCP] Error al cerrar el canal: " + e.getMessage());
            }
        }
    }

    private void finalizar(String motivo) throws IOException {
        if (!abierto.compareAndSet(true, false)) {
            return;
        }

        IOException errorCierre = null;
        try {
            socket.close();
        } catch (IOException e) {
            errorCierre = e;
        } finally {
            notificar(TipoEventoConexion.DESCONECTADO, null, motivo);
        }
        if (errorCierre != null) {
            throw errorCierre;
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

    private static void validarMensaje(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("El mensaje TCP no puede estar vacio.");
        }
        if (bytes.length > TAMANO_MAXIMO_MENSAJE) {
            throw new IllegalArgumentException("El mensaje excede el limite de "
                    + TAMANO_MAXIMO_MENSAJE + " bytes.");
        }
    }
}
