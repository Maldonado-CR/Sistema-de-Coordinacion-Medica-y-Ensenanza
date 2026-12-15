/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.AsignacionTutor;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author Maria Jose
 */
public interface IAsignacionTutorRepositorio {
    
    OperacionResultado asignarTutor(AsignacionTutor asignacion, int idUsuarioEjecutor) 
            throws BaseDatosException;
    
    int contarTutoradosVigentes(int idPersonalTutor) throws BaseDatosException;
}
