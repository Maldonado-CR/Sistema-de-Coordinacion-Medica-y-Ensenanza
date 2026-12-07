/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.excepciones;

/**
 *
 * @author Maria Jose
 */
public class BaseDatosException extends Exception {
    
    public BaseDatosException(String mensaje) {
        super(mensaje);
    }
    
    public BaseDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
