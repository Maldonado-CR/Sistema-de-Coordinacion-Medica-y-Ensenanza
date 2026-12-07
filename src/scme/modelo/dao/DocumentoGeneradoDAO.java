/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IDocumentoGeneradoRepositorio;
import scme.dominio.pojo.DocumentoGenerado;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class DocumentoGeneradoDAO implements IDocumentoGeneradoRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(DocumentoGeneradoDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final String LOG_ERROR_REGISTRO = "Error al registrar el documento generado "
            + "en la base de datos.";

    @Override
    public OperacionResultado registrarDocumentoGenerado(DocumentoGenerado documento) 
    throws BaseDatosException {
        
        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_REGISTRAR_DOCUMENTO);
        
        String consultaDocumento = "INSERT INTO documentosGenerados (tipoOficio, nombreArchivo, "
                + "rutaArchivo, fechaEmision, idEstudiante, idUsuarioGenerador) "
                + "VALUES (?, ?, ?, NOW(), ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consultaDocumento)) {

            sentencia.setString(1, documento.getTipoOficio());
            sentencia.setString(2, documento.getNombreArchivo());
            sentencia.setString(3, documento.getRutaArchivo());
            sentencia.setInt(4, documento.getIdEstudiante());
            sentencia.setInt(5, documento.getIdUsuarioGenerador());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > SIN_FILAS) {
                resultado.setError(false);
                resultado.setMensaje(ConstantesMensajesSistema.DOCUMENTO_REGISTRADO);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,LOG_ERROR_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }
}
