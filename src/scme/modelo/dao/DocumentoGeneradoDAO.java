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

/**
 *
 * @author Maria Jose
 */
public class DocumentoGeneradoDAO implements IDocumentoGeneradoRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(DocumentoGeneradoDAO.class.getName());

    @Override
    public OperacionResultado registrarDocumentoGenerado(DocumentoGenerado documento) {
        
        OperacionResultado resultado = new OperacionResultado(true,"Error de conexión a "
                + "la base de datos, intente más tarde.");
        
        String consulta = "INSERT INTO documentosGenerados (tipoOficio, nombreArchivo, "
                + "rutaArchivo, fechaEmision, idEstudiante, idUsuarioGenerador) "
                + "VALUES (?, ?, ?, NOW(), ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, documento.getTipoOficio());
            sentencia.setString(2, documento.getNombreArchivo());
            sentencia.setString(3, documento.getRutaArchivo());
            sentencia.setInt(4, documento.getIdEstudiante());
            sentencia.setInt(5, documento.getIdUsuarioGenerador());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                resultado.setError(false);
                resultado.setMensaje(
                        "Documento generado registrado exitosamente.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,"Error al registrar el documento generado.", ex);
        }
        return resultado;
    }
}
