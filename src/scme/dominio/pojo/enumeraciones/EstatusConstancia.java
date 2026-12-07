/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author Maria Jose
 */
public enum EstatusConstancia {
    
    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada");
    
    private final String descripcion;
    
    EstatusConstancia(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public static EstatusConstancia obtenerPorDescripcion(String descripcion) {
        EstatusConstancia estatusEncontrado = null;
        
        if (descripcion != null) {
            for (EstatusConstancia estatusActual : values()) {
                if (estatusActual.getDescripcion().equalsIgnoreCase(descripcion.trim())) {
                    estatusEncontrado = estatusActual;
                    break;
                }
            }
        }
        
        return estatusEncontrado;
    }
    
    @Override
    public String toString() {
        return descripcion;
    }
    
}
