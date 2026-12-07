/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author cinth
 */
public enum EstatusUsuarioEnum {
    ACTIVO(1, "Activo"),
    BLOQUEADO(2, "Bloqueado"),
    INACTIVO(3, "Inactivo");

    private final int idEstatus;
    private final String nombre;

    EstatusUsuarioEnum(int idEstatus, String nombre) {
        this.idEstatus = idEstatus;
        this.nombre = nombre;
    }

    public int getIdEstatus() {
        return idEstatus;
    }

    public String getNombre() {
        return nombre;
    }
    
    public static EstatusUsuarioEnum obtenerPorId(int idEstatus) {
        EstatusUsuarioEnum estatusEncontrado = null;
        for (EstatusUsuarioEnum estatusActual : values()) {
            if (estatusActual.getIdEstatus() == idEstatus) {
                estatusEncontrado = estatusActual;
                break;
            }
        }
        return estatusEncontrado;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
