package salida;

import comunes.ContextoConexion;
import comunes.Observer;
import comunes.TipoEventoConexion;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Administrador de canales TCP persistentes usados por un cliente.
 */
public class DispatcherTCP implements IDispatcher, Observer {
    private final Map<String, ClienteTCP> canales = new ConcurrentHashMap<>();
    private final Map<Destino, String> destinos = new ConcurrentHashMap<>();
    private final Map<String, Destino> destinoPorCanal = new ConcurrentHashMap<>();
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private volatile ContextoConexion contextoActual;

    @Override
    public synchronized String conectar(String host, int puerto) throws IOException {
        Destino destino = new Destino(host, puerto);
        String canalExistente = destinos.get(destino);
        if (canalExistente != null) {
            ClienteTCP clienteExistente = canales.get(canalExistente);
            if (clienteExistente != null && clienteExistente.estaConectado()) {
                return canalExistente;
            }
            destinos.remove(destino, canalExistente);
            canales.remove(canalExistente);
        }

        ClienteTCP cliente = new ClienteTCP();
        cliente.addObserver(this);
        String canalId = cliente.conectar(host, puerto);
        canales.put(canalId, cliente);
        destinos.put(destino, canalId);
        destinoPorCanal.put(canalId, destino);
        return canalId;
    }

    @Override
    public void enviar(String canalId, byte[] bytes) throws IOException {
        ClienteTCP cliente = canales.get(canalId);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        cliente.enviar(bytes);
    }

    @Override
    public void dispatch(String host, int puerto, byte[] bytes) throws IOException {
        validarMensaje(bytes);
        String canalId = conectar(host, puerto);
        enviar(canalId, bytes);
    }

    @Override
    public synchronized void desconectar(String canalId) throws IOException {
        ClienteTCP cliente = canales.get(canalId);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        cliente.desconectar();
    }

    @Override
    public List<String> getCanalesActivos() {
        return new ArrayList<>(canales.keySet());
    }

    @Override
    public void close() throws IOException {
        IOException errorCierre = null;
        for (String canalId : getCanalesActivos()) {
            ClienteTCP cliente = canales.get(canalId);
            if (cliente == null) {
                continue;
            }
            try {
                cliente.close();
            } catch (IOException e) {
                if (errorCierre == null) {
                    errorCierre = e;
                } else {
                    errorCierre.addSuppressed(e);
                }
            }
        }
        if (errorCierre != null) {
            throw errorCierre;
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

    @Override
    public synchronized void update(ContextoConexion contexto) {
        if (contexto.getTipoEvento() == TipoEventoConexion.DESCONECTADO) {
            canales.remove(contexto.getCanalId());
            Destino destino = destinoPorCanal.remove(contexto.getCanalId());
            if (destino != null) {
                destinos.remove(destino, contexto.getCanalId());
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
                System.err.println("[Dispatcher] Error en observador: " + e.getMessage());
            }
        }
    }

    private static void validarMensaje(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("El mensaje TCP no puede estar vacio.");
        }
        if (bytes.length > comunes.CanalTCP.TAMANO_MAXIMO_MENSAJE) {
            throw new IllegalArgumentException("El mensaje excede el limite de "
                    + comunes.CanalTCP.TAMANO_MAXIMO_MENSAJE + " bytes.");
        }
    }

    private record Destino(String host, int puerto) {
        private Destino {
            if (host == null || host.isBlank()) {
                throw new IllegalArgumentException("El host no puede estar vacio.");
            }
            if (puerto < 1 || puerto > 65535) {
                throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
            }
        }
    }
}
