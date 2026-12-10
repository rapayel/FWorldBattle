package salida;

import comunes.ICanalEmisor;
import comunes.Subject;
import java.io.IOException;
import java.util.List;

/**
 * Contrato de cliente para abrir, usar y observar canales TCP persistentes.
 */
public interface IDispatcher extends ICanalEmisor, Subject, AutoCloseable {
    String conectar(String host, int puerto) throws IOException;

    void dispatch(String host, int puerto, byte[] bytes) throws IOException;

    void desconectar(String canalId) throws IOException;

    List<String> getCanalesActivos();

    @Override
    void close() throws IOException;
}
