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
    CONCLUIDA("Concluida");


    private final String descripcion;

    EstatusAsignacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstatusAsignacion obtenerPorDescripcion(String descripcion) {
        EstatusAsignacion estatusEncontrado = null;
        if (descripcion != null) {
            for (EstatusAsignacion estatusActual : values()) {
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
