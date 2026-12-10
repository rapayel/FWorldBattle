/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comunes;

/**
 * Evento asociado a un canal TCP y a un extremo de la conexión.
 */
public class ContextoConexion {

    private final String canalId;
    private final String host;
    private final int puerto;
    private final TipoEventoConexion tipoEvento;
    private final byte[] bytes;
    private final String motivo;

    public ContextoConexion(String host, int puerto, byte[] bytes) {
        this(null, host, puerto, TipoEventoConexion.MENSAJE, bytes, null);
    }

    public ContextoConexion(
            String canalId,
            String host,
            int puerto,
            TipoEventoConexion tipoEvento,
            byte[] bytes,
            String motivo) {
        this.canalId = canalId;
        this.host = host;
        this.puerto = puerto;
        this.tipoEvento = tipoEvento;
        this.bytes = bytes != null ? bytes.clone() : null;
        this.motivo = motivo;
    }

    public String getCanalId() {
        return canalId;
    }

    public String getHost() {
        return host;
    }

    public int getPuerto() {
        return puerto;
    }

    public TipoEventoConexion getTipoEvento() {
        return tipoEvento;
    }

    public byte[] getBytes() {
        return bytes != null ? bytes.clone() : null;
    }

    public String getMotivo() {
        return motivo;
    }
}