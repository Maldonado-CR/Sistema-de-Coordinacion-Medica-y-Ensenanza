/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author Maria Jose
 */
public enum TipoRegistroAsistencia {
    
    ENTRADA("Entrada"),
    SALIDA("Salida");
    
    private final String descripcion;
    
    TipoRegistroAsistencia(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public static TipoRegistroAsistencia obtenerPorDescripcion(String descripcion) {
        TipoRegistroAsistencia tipoEncontrado = null;
        
        if (descripcion != null) {
            for (TipoRegistroAsistencia tipoActual : values()) {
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
