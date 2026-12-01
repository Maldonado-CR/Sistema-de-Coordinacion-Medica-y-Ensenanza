/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.OperacionResultado;

/**
 *
 * @author Maria Jose
 */
public interface IConstanciaRepositorio {
    
    OperacionResultado registrarConstancia(Constancia constancia);
    
    OperacionResultado validarConstancia(Constancia constancia);
    
    List<Constancia> obtenerConstanciasPendientes();
}
