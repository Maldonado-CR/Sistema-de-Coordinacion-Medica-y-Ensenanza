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

/**
 *
 * @author Maria Jose
 */
public class AsistenciaDAO implements IAsistenciaRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(AsistenciaDAO.class.getName());
    private static final String ORIGEN_NORMAL = "Normal";

    @Override
    public OperacionResultado registrarAsistencia(Asistencia asistencia) {
        OperacionResultado resultado = new OperacionResultado(true, "Error de conexión a la "
                + "base de datos, intente más tarde.");
        
        String consulta = "INSERT INTO asistencias (tipoRegistro, origen, fechaHora, "
                + "idEstudiante) VALUES (?, ?, NOW(), ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, asistencia.getTipoRegistro());
            sentencia.setString(2, ORIGEN_NORMAL);
            sentencia.setInt(3, asistencia.getIdEstudiante());

            int filasAfectadas = sentencia.executeUpdate();
            
            if (filasAfectadas > 0) {
                resultado.setError(false);
                resultado.setMensaje("Asistencia registrada correctamente.");
            }
        } catch (SQLException ex) {LOGGER.log(Level.SEVERE, "Error al registrar la "
                + "asistencia del estudiante.",ex);
        }
        return resultado;
    }

    @Override
    public String obtenerUltimoTipoRegistro(int idEstudiante) {
        
        String ultimoTipo = null;
        String consulta = "SELECT tipoRegistro FROM asistencias "
                + "WHERE idEstudiante = ? "
                + "ORDER BY fechaHora DESC LIMIT 1";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idEstudiante);
            
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    ultimoTipo = resultados.getString("tipoRegistro");
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,"Error al consultar el último registro de asistencia.", ex);
        }
        return ultimoTipo;
    }
}
