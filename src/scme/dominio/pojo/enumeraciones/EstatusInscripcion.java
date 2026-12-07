/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author Maria Jose
 */
public enum EstatusInscripcion {

    INSCRITO("Inscrito"),
    APROBADO("Aprobado"),
    REPROBADO("Reprobado");

    private final String descripcion;

    EstatusInscripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstatusInscripcion obtenerPorDescripcion(String descripcion) {
        EstatusInscripcion estatusEncontrado = null;

        if (descripcion != null) {
            for (EstatusInscripcion estatusActual : values()) {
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
