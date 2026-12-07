/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author Maria Jose
 */
public enum TipoEstudianteEnum {
    
    MEDICO_RESIDENTE(1, "Médico Residente"),
    MEDICO_SERVICIO_SOCIAL(2, "Médico Servicio Social"),
    ENFERMERIA(3, "Enfermería"),
    NUTRICION(4, "Nutrición"),
    ODONTOLOGIA(5, "Odontología");
    
    private final int idTipoEstudiante;
    private final String nombre;
    
    TipoEstudianteEnum(int idTipoEstudiante, String nombre) {
        this.idTipoEstudiante = idTipoEstudiante;
        this.nombre = nombre;
    }
    
    public int getIdTipoEstudiante() {
        return idTipoEstudiante;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public static TipoEstudianteEnum obtenerPorId(int idTipoEstudiante) {
        TipoEstudianteEnum tipoEncontrado = null;
        for (TipoEstudianteEnum tipoActual : values()) {
            if (tipoActual.getIdTipoEstudiante() == idTipoEstudiante) {
                tipoEncontrado = tipoActual;
                break;
            }
        }
        
        return tipoEncontrado;
    }
}
