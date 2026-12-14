/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salida;

import comunes.CanalUDP;
import comunes.ContextoConexion;
import comunes.Observer;
import comunes.Subject;
import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Cliente UDP con un canal virtual bidireccional enlazado a un destino remoto.
 */
public class ClienteUDP implements Subject, AutoCloseable {
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private volatile CanalUDP canal;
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

        DatagramSocket socket = new DatagramSocket();
        try {
            InetSocketAddress destino = new InetSocketAddress(host, puerto);
            if (destino.isUnresolved()) {
                throw new IOException("No se pudo resolver el host: " + host);
            }
            socket.connect(destino);

            CanalUDP nuevoCanal = new CanalUDP(
                    UUID.randomUUID().toString(),
                    socket,
                    true,
                    destino,
                    this::publicar
            );
            this.host = host;
            this.puerto = puerto;
            this.canal = nuevoCanal;
            nuevoCanal.iniciar();
            return nuevoCanal.getCanalId();
        } catch (IOException | RuntimeException e) {
            socket.close();
            throw e;
        }
    }

    public void enviar(byte[] bytes) throws IOException {
        CanalUDP canalActual = canal;
        if (canalActual == null || !canalActual.estaAbierto()) {
            throw new IOException("El cliente no tiene un canal UDP activo.");
        }
        canalActual.enviar(bytes);
    }

    public String getCanalId() {
        CanalUDP canalActual = canal;
        return canalActual != null && canalActual.estaAbierto() ? canalActual.getCanalId() : null;
    }

    public boolean estaConectado() {
        CanalUDP canalActual = canal;
        return canalActual != null && canalActual.estaAbierto();
    }

    public void desconectar() {
        CanalUDP canalActual = canal;
        if (canalActual != null) {
            canalActual.close();
        }
    }

    @Override
    public void close() {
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
                System.err.println("[ClienteUDP] Error en observador: " + e.getMessage());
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