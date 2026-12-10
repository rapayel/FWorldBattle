/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package entrada;

import comunes.ContextoConexion;

/**
 * Puerto de entrada para eventos y mensajes recibidos por un canal.
 */
public interface IReceptorExterno {
    void recibir(ContextoConexion contexto);
}
