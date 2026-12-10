/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salida;


/**
 * Fábrica del administrador de canales utilizado por los clientes.
 */
public class DispatcherFactory {

    public static IDispatcher crearDispatcher() {
        return new Dispatcher();
    }
}