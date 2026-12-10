package comunes;

import java.io.IOException;

public interface ICanalEmisor {
    void enviar(String canalId, byte[] bytes) throws IOException;
}
