/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entrada;

import comunes.ContextoConexion;
import comunes.Observer;

/**
 * Observer del flujo de entrada.
 *
 * Recibe el contexto notificado por ServidorTCP y entrega los bytes al
 * subsistema externo.
 */
public class Receptor implements Observer {

    /**
     * Contrato externo que consumirá los bytes recibidos.
     */
    private final IReceptorExterno receptorExterno;

    public Receptor(IReceptorExterno receptorExterno) {
        if (receptorExterno == null) {
            throw new IllegalArgumentException("El receptor externo no puede ser nulo.");
        }
        this.receptorExterno = receptorExterno;
    }

    /**
     * Recibe el contexto de comunicación y delega sus bytes al receptor externo.
     *
     * @param contexto contexto recibido desde el Subject
     */
    @Override
    public void update(ContextoConexion contexto) {
        if (contexto == null) {
            System.out.println("[Receptor] Contexto inválido.");
            return;
        }

        receptorExterno.recibir(contexto);
    }
}