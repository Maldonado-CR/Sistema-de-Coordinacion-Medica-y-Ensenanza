/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.sql.Date;
import java.util.List;
import scme.dominio.pojo.DocumentoGenerado;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.TipoReporte;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author Maria Jose
 */
public interface IDocumentoGeneradoRepositorio {
    
    OperacionResultado registrarDocumentoGenerado(DocumentoGenerado documento)
            throws BaseDatosException;
    
    List<String[]> obtenerDatosReporte(TipoReporte tipoReporte, Date fechaInicio, Date fechaFin) 
            throws BaseDatosException;
}
