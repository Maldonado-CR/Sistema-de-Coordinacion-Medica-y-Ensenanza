/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.Guardia;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface IGuardiaRepositorio {
    /**
     * Obtiene los estudiantes activos que cuentan con un área clínica vigente asignada.
     */
    public List<Estudiante> obtenerEstudiantesConAreaVigente()throws BaseDatosException;

    /**
     * Obtiene el identificador del área clínica vigente de un estudiante.
     */
    public int obtenerIdAreaVigenteEstudiante(int idEstudiante)throws BaseDatosException;

    /**
     * Verifica si un intervalo de fechas y horas se empalma con otra guardia del estudiante.
     */
    public boolean existeEmpalmeGuardia(int idEstudiante, String fechaInicio,
            String fechaFin, int idGuardiaExcluir)throws BaseDatosException;

    /**
     * Registra una nueva guardia clínica en la base de datos.
     */
    public boolean registrarGuardia(Guardia guardia, int idUsuarioEjecutor)throws BaseDatosException;

    /**
     * Obtiene todas las guardias clínicas registradas para su selección y edición.
     */
    public List<Guardia> obtenerGuardiasRegistradas()throws BaseDatosException;

    /**
     * Actualiza las fechas, horas, duración y estado de una guardia existente.
     */
    public boolean modificarGuardia(Guardia guardia, int idUsuarioEjecutor)throws BaseDatosException;
}

