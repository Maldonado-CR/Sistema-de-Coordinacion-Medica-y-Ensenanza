/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Area;
import scme.dominio.pojo.AsignacionArea;
import scme.dominio.pojo.Estudiante;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface IAsignacionAreaRepositorio {

    /**
     * Obtiene los estudiantes con estatus activo disponibles para rotación.
     */
    public List<Estudiante> obtenerEstudiantesActivos()throws BaseDatosException;

    /**
     * Obtiene las áreas clínicas activas dentro de la unidad médica.
     */
    public List<Area> obtenerAreasActivas()throws BaseDatosException;

    /**
     * Cuenta cuántos estudiantes tienen una asignación vigente en un área específica.
     */
    public int contarEstudiantesEnArea(int idArea)throws BaseDatosException;

    /**
     * Verifica si un estudiante ya eligió un área clínica en el periodo semestral indicado.
     */
    public boolean tieneAsignacionEnPeriodo(int idEstudiante, String periodo)throws BaseDatosException;

    /**
     * Registra la nueva asignación clínica del periodo concluyendo la del semestre anterior.
     */
    public boolean asignarAreaEstudiante(AsignacionArea asignacion, int idUsuarioEjecutor)throws BaseDatosException;
}

