/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.Asistencia;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author Maria Jose
 */
public interface IAsistenciaRepositorio {
    
    OperacionResultado registrarAsistencia(Asistencia asistencia) throws BaseDatosException;
    
    String obtenerUltimoTipoRegistro(int idEstudiante) throws BaseDatosException;
}
