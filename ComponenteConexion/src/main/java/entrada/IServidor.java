/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package entrada;

import comunes.ICanalEmisor;
import comunes.Subject;
import java.io.IOException;
import java.util.List;

/**
 * Contrato común para servidores de red (TCP o UDP).
 */
public interface IServidor extends Subject, ICanalEmisor, AutoCloseable {
    void iniciar() throws IOException;

    void detener();

    int getPuertoLocal();

    List<String> getCanalesActivos();

    boolean estaConectado(String canalId);

    void desconectar(String canalId) throws IOException;

    @Override
    void close();
}