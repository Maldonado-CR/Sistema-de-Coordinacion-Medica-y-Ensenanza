/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Curso;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface ICursoRepositorio {
    /**
     * Verifica si ya existe un curso con el mismo nombre dentro de un periodo escolar.
     */
    public boolean existeCursoEnPeriodo(String nombreCurso, String periodo)throws BaseDatosException;
    
    /**
     * Cuenta el total de cursos registrados dentro de un periodo escolar semestral.
     */
    public int contarCursosPorPeriodo(String periodo)throws BaseDatosException;

    /**
     * Inserta un nuevo curso académico o taller clínico en la base de datos.
     */
    public boolean registrarCurso(Curso curso, int idUsuarioEjecutor)throws BaseDatosException;
    
    List<Curso> obtenerCursosActivos() throws BaseDatosException;
}
