/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author Maria Jose
 */
public enum TipoReporte {
    ASISTENCIAS("Asistencias"),
    CURSOS("Cursos"),
    GUARDIAS("Guardias");
    
    private final String descripcion;
    
    TipoReporte(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public static TipoReporte obtenerPorDescripcion(String descripcion) {
        TipoReporte tipoEncontrado = null;
        
        if (descripcion != null) {
            for (TipoReporte tipoActual : values()) {
                if (tipoActual.getDescripcion().equalsIgnoreCase(descripcion.trim())) {
                    tipoEncontrado = tipoActual;
                    break;
                }
            }
        }
        
        return tipoEncontrado;
    }
    
    @Override
    public String toString() {
        return descripcion;
    }
}
