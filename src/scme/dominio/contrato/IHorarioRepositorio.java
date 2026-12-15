/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.Horario;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface IHorarioRepositorio {
    /**
     * Obtiene los turnos clínicos regulares asignados a un estudiante.
     */
    public List<Horario> obtenerHorariosPorEstudiante(int idEstudiante)throws BaseDatosException;

    /**
     * Obtiene las guardias clínicas programadas a un estudiante aplicando filtro de estado.
     */
    public List<Guardia> obtenerGuardiasPorEstudiante(int idEstudiante, String filtroEstado)throws BaseDatosException;
    
    public int obtenerIdEstudiantePorUsuario(int idUsuario) throws BaseDatosException;

}
