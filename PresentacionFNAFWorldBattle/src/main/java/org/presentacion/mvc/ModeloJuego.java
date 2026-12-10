/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.presentacion.mvc;

import org.presentacion.interfaces.*;
import java.util.concurrent.CopyOnWriteArrayList;
import org.dtos.RespuestaServidorDTO;
/**
 *
 * @author lagar
 */
public class ModeloJuego implements IModeloJuego{
    private final CopyOnWriteArrayList<Observador> observadores = new CopyOnWriteArrayList<>();
    private volatile RespuestaServidorDTO respuesta;
    private volatile String error;
    private volatile String idJugador;
    private volatile boolean anfitrion;

    @Override
    public void actualizar(RespuestaServidorDTO respuesta) {
        this.respuesta = respuesta;
        this.error = respuesta != null && !respuesta.isExitosa() ? respuesta.getMensaje() : null;
        if (respuesta != null) {
            if (respuesta.getIdJugador() != null) {
                idJugador = respuesta.getIdJugador();
            } else if (!anfitrion && respuesta.getIdSolicitud() != null) {
                idJugador = respuesta.getIdSolicitud();
            }
        }
        notificarObservadores();
    }

    @Override
    public void informarError(String mensaje) {
        error = mensaje;
        notificarObservadores();
    }

    @Override
    public RespuestaServidorDTO getRespuesta() {
        return respuesta;
    }

    @Override
    public String getError() {
        return error;
    }

    @Override
    public String getIdJugador() {
        return idJugador;
    }

    @Override
    public boolean esAnfitrion() {
        return anfitrion;
    }

    @Override
    public void establecerRol(String idJugador, boolean anfitrion) {
        this.idJugador = idJugador;
        this.anfitrion = anfitrion;
    }

    @Override
    public void agregarObservador(Observador observador) {
        if (observador != null) {
            observadores.addIfAbsent(observador);
        }
    }

    @Override
    public void quitarObservador(Observador observador) {
        observadores.remove(observador);
    }

    private void notificarObservadores() {
        for (Observador observador : observadores) {
            observador.update(this);
        }
    }
}
