/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salida;

import comunes.CanalUDP;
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
 * Administrador de canales UDP usados por un cliente.
 */
public class DispatcherUDP implements IDispatcher, Observer {
    private final Map<String, ClienteUDP> canales = new ConcurrentHashMap<>();
    private final Map<Destino, String> destinos = new ConcurrentHashMap<>();
    private final Map<String, Destino> destinoPorCanal = new ConcurrentHashMap<>();
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private volatile ContextoConexion contextoActual;

    @Override
    public synchronized String conectar(String host, int puerto) throws IOException {
        Destino destino = new Destino(host, puerto);
        String canalExistente = destinos.get(destino);
        if (canalExistente != null) {
            ClienteUDP clienteExistente = canales.get(canalExistente);
            if (clienteExistente != null && clienteExistente.estaConectado()) {
                return canalExistente;
            }
            destinos.remove(destino, canalExistente);
            canales.remove(canalExistente);
        }

        ClienteUDP cliente = new ClienteUDP();
        cliente.addObserver(this);
        String canalId = cliente.conectar(host, puerto);
        canales.put(canalId, cliente);
        destinos.put(destino, canalId);
        destinoPorCanal.put(canalId, destino);
        return canalId;
    }

    @Override
    public void enviar(String canalId, byte[] bytes) throws IOException {
        ClienteUDP cliente = canales.get(canalId);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe un canal activo con ese id.");
        }
        cliente.enviar(bytes);
    }

    @Override
    public void dispatch(String host, int puerto, byte[] bytes) throws IOException {
        CanalUDP.validarMensaje(bytes);
        String canalId = conectar(host, puerto);
        enviar(canalId, bytes);
    }

    @Override
    public synchronized void desconectar(String canalId) {
        ClienteUDP cliente = canales.get(canalId);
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
    public void close() {
        for (String canalId : getCanalesActivos()) {
            ClienteUDP cliente = canales.get(canalId);
            if (cliente != null) {
                cliente.close();
            }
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
                System.err.println("[DispatcherUDP] Error en observador: " + e.getMessage());
            }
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