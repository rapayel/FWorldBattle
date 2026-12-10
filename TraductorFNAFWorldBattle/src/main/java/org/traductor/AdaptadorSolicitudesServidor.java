package org.traductor;

import comunes.ContextoConexion;
import comunes.ICanalEmisor;
import comunes.TipoEventoConexion;
import entrada.IReceptorExterno;
import java.io.IOException;
import java.io.UncheckedIOException;

public final class AdaptadorSolicitudesServidor implements IReceptorExterno {
    private final ProcesadorSolicitudesServidor procesador;
    private final ICanalEmisor emisor;

    public AdaptadorSolicitudesServidor(ProcesadorSolicitudesServidor procesador, ICanalEmisor emisor) {
        if (procesador == null || emisor == null) {
            throw new IllegalArgumentException("El procesador y el emisor de canales son obligatorios.");
        }
        this.procesador = procesador;
        this.emisor = emisor;
    }

    @Override
    public void recibir(ContextoConexion contexto) {
        if (contexto.getTipoEvento() != TipoEventoConexion.MENSAJE) {
            return;
        }

        try {
            byte[] respuesta = procesador.procesar(contexto.getBytes());
            emisor.enviar(contexto.getCanalId(), respuesta);
        } catch (IllegalArgumentException | UncheckedIOException | IOException e) {
            System.err.println("[Traductor] No se pudo procesar la solicitud: " + e.getMessage());
        }
    }
}
