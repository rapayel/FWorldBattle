/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package org.presentacion.interfaces;

import org.dtos.RespuestaServidorDTO;

/**
 *
 * @author lagar
 */
public interface IModeloJuego {
    void actualizar(RespuestaServidorDTO respuesta);

    void informarError(String mensaje);

    RespuestaServidorDTO getRespuesta();

    String getError();

    String getIdJugador();

    boolean esAnfitrion();

    void establecerRol(String idJugador, boolean anfitrion);

    void agregarObservador(Observador observador);

    void quitarObservador(Observador observador);
}
