package org.intepretador;

import comunes.ContextoConexion;
import comunes.TipoEventoConexion;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.dtos.IDTO;
import org.dtos.RespuestaServidorDTO;
import org.presentacion.interfaces.IModeloJuego;
import org.presentacion.interfaces.IInterpretadorJuego;
import salida.DispatcherFactory;
import salida.IDispatcher;

public final class InterpretadorJuego implements IInterpretadorJuego, comunes.Observer {
    private final IModeloJuego modelo;
    private final IDispatcher dispatcher;
    private volatile String canalId;

    public InterpretadorJuego(IModeloJuego modelo) {
        if (modelo == null) {
            throw new IllegalArgumentException("El modelo de presentacion es obligatorio.");
        }
        this.modelo = modelo;
        this.dispatcher = DispatcherFactory.crearDispatcherUDP();
        this.dispatcher.addObserver(this);
    }

    @Override
    public void conectar(String host, int puerto) throws IOException {
        canalId = dispatcher.conectar(host, puerto);
    }

    @Override
    public void enviar(IDTO solicitud) throws IOException {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula.");
        }
        String canalActual = canalId;
        if (canalActual == null) {
            throw new IOException("No hay un canal abierto con el servidor.");
        }
        dispatcher.enviar(canalActual, Serealizador.objetoABytes(solicitud));
    }

    @Override
    public void close() throws IOException {
        dispatcher.close();
        canalId = null;
    }

    @Override
    public void update(ContextoConexion contexto) {
        if (contexto.getTipoEvento() == TipoEventoConexion.DESCONECTADO) {
            if (contexto.getCanalId().equals(canalId)) {
                canalId = null;
                modelo.informarError("Se perdio la conexion con el servidor: " + contexto.getMotivo());
            }
            return;
        }
        if (contexto.getTipoEvento() != TipoEventoConexion.MENSAJE) {
            return;
        }

        try {
            IDTO objeto = Serealizador.bytesAObjeto(contexto.getBytes());
            if (!(objeto instanceof RespuestaServidorDTO respuesta)) {
                modelo.informarError("El servidor devolvio una respuesta incompatible.");
                return;
            }
            modelo.actualizar(respuesta);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            modelo.informarError("No se pudo interpretar la respuesta del servidor: " + e.getMessage());
        }
    }
}
