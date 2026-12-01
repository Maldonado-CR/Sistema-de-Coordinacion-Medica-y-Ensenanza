/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;

/**
 *
 * @author Maria Jose
 */
public interface IEstudianteRepositorio {
    
    OperacionResultado registrarEstudiante(Estudiante estudiante);
    
    OperacionResultado modificarEstudiante(Estudiante estudiante);
    
    Estudiante obtenerEstudiantePorMatricula(String matricula);
}
