/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author cinth
 */
public enum EstatusAsignacion {
    VIGENTE("Vigente"),
    FINALIZADA("Finalizada"),
    COMPLETADA("Completada");

    private final String descripcion;

    EstatusAsignacion(String descripcion) {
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
