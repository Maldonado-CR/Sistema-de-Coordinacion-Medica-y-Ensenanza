/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author Maria Jose
 */
public interface IEstudianteRepositorio {
    
    OperacionResultado registrarEstudiante(Usuario usuario, Estudiante estudiante, 
            String password) throws BaseDatosException;
    
    OperacionResultado modificarEstudiante(Estudiante estudiante) throws BaseDatosException;
    
    Estudiante obtenerEstudiantePorMatricula(String matricula) throws BaseDatosException;
    
    boolean existeMatricula(String matricula) throws BaseDatosException;
    
    boolean existeCorreo(String correo) throws BaseDatosException;
    
    boolean existeCorreoEnOtroUsuario(String correo, int idUsuario) throws BaseDatosException;
    
    List<Estudiante> obtenerEstudiantesActivos() throws BaseDatosException; 
}
