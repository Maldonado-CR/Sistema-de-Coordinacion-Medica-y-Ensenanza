/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author Maria Jose
 */
public enum EstatusGuardia {
    
    PROGRAMADA("Programada"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada"),
    INASISTENCIA("Inasistencia");
    
    private final String descripcion;
    
    EstatusGuardia(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
    
}
