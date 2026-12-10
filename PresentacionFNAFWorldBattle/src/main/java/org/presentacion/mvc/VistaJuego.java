/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.presentacion.mvc;

import org.presentacion.interfaces.IModeloDatos;
import org.presentacion.interfaces.Observador;

/**
 *
 * @author lagar
 */
public class VistaJuego implements Observador{

    public void update(IModeloDatos modelo) {
        actualizarVista(modelo);
    }
    
    private void actualizarVista(IModeloDatos modelo){
        
    }
}
