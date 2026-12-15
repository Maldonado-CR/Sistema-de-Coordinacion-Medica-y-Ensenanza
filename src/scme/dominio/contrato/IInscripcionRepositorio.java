/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Inscripcion;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author Maria Jose
 */
public interface IInscripcionRepositorio {
    
    OperacionResultado asignarCalificacion(int idInscripcion, Double calificacionFinal, String estatus)
            throws BaseDatosException;
    
    List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) throws BaseDatosException;
    
    List<Inscripcion> obtenerInscripcionesPorUsuario(int idUsuario) throws BaseDatosException;
}
