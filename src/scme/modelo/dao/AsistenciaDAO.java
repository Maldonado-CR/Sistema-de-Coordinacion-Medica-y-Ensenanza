/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IAsistenciaRepositorio;
import scme.dominio.pojo.Asistencia;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class AsistenciaDAO implements IAsistenciaRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(AsistenciaDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final String ORIGEN_NORMAL = "Normal";
    private static final String COLUMNA_TIPO_REGISTRO = "tipoRegistro";
    private static final String LOG_ERROR_REGISTRO = "Error al registrar la asistencia del estudiante";
    private static final String LOG_ERROR_ULTIMO_REGISTRO = "Error al consultar el último "
            + "registro de asistencia";

    @Override
    public OperacionResultado registrarAsistencia(Asistencia asistencia) throws BaseDatosException {
        
        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_REGISTRAR_ASISTENCIA);
        
        String consultaAsistencia = "INSERT INTO asistencias (tipoRegistro, origen, fechaHora, "
                + "idEstudiante) VALUES (?, ?, NOW(), ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consultaAsistencia)) {

            sentencia.setString(1, asistencia.getTipoRegistro());
            sentencia.setString(2, ORIGEN_NORMAL);
            sentencia.setInt(3, asistencia.getIdEstudiante());

            int filasAfectadas = sentencia.executeUpdate();
            
            if (filasAfectadas > SIN_FILAS) {
                resultado.setError(false);
                resultado.setMensaje(ConstantesMensajesSistema.ASISTENCIA_REGISTRADA);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }

    @Override
    public String obtenerUltimoTipoRegistro(int idEstudiante) throws BaseDatosException {
        
        String ultimoTipo = null;
        
        String consultaTipoRegistro = "SELECT tipoRegistro FROM asistencias "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fechaHora DESC LIMIT 1";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consultaTipoRegistro)) {
            
            sentencia.setInt(1, idEstudiante);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    ultimoTipo = resultados.getString(COLUMNA_TIPO_REGISTRO);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,LOG_ERROR_ULTIMO_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return ultimoTipo;
    }
}
