/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author Maria Jose
 */
public interface IConstanciaRepositorio {
    
    OperacionResultado registrarConstancia(Constancia constancia) throws BaseDatosException;
    
    OperacionResultado validarConstancia(Constancia constancia) throws BaseDatosException;
    
    List<Constancia> obtenerConstanciasPorEstatus(String estatus) throws BaseDatosException;
    
    List<Constancia> obtenerTodasLasConstancias() throws BaseDatosException;
    
    boolean existeConstanciaPorInscripcion(int idInscripcion) throws BaseDatosException;
}
