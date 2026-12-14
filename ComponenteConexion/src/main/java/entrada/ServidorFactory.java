/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entrada;

/**
 * Fábrica de servidores de red para el componente de entrada.
 */
public class ServidorFactory {

    public static IServidor crearServidorTCP(int puerto) {
        return new ServidorTCP(puerto);
    }

    public static IServidor crearServidorUDP(int puerto) {
        return new ServidorUDP(puerto);
    }
}