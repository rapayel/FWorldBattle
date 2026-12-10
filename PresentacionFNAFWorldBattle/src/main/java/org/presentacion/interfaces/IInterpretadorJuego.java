package org.presentacion.interfaces;

import java.io.IOException;
import org.dtos.IDTO;

/**
 * Puerto que usa el controlador para comunicarse con el servidor.
 */
public interface IInterpretadorJuego extends AutoCloseable {
    void conectar(String host, int puerto) throws IOException;

    void enviar(IDTO solicitud) throws IOException;

    @Override
    void close() throws IOException;
}
