/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IAsignacionTutorRepositorio;
import scme.dominio.pojo.AsignacionTutor;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.ConexionBaseDatos;

/**
 *
 * @author Maria Jose
 */
public class AsignacionTutorDAO implements IAsignacionTutorRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(AsignacionTutorDAO.class.getName());
    private static final String ESTATUS_VIGENTE = "Vigente";
    private static final String ESTATUS_FINALIZADA = "Finalizada";
    private static final int ERROR_CONSULTA = -1;

    @Override
    public OperacionResultado asignarTutor(AsignacionTutor asignacion) {
        
        OperacionResultado resultado = new OperacionResultado(true, "Error de conexión "
                + "a la base de datos, intente más tarde.");
       
        String consultaCerrarPrevia = "UPDATE asignacionesTutores SET estatus = ?, "
                + "fechaFin = CURDATE() WHERE idEstudiante = ? AND estatus = ?";
        
        String consultaInsertar = "INSERT INTO asignacionesTutores (fechaInicio, estatus, "
                + "idEstudiante, idPersonalTutor) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentenciaCerrar = conexion.prepareStatement(consultaCerrarPrevia);
             PreparedStatement sentenciaInsertar = conexion.prepareStatement(consultaInsertar)) {

            sentenciaCerrar.setString(1, ESTATUS_FINALIZADA);
            sentenciaCerrar.setInt(2, asignacion.getIdEstudiante());
            sentenciaCerrar.setString(3, ESTATUS_VIGENTE);
            sentenciaCerrar.executeUpdate();

            Date fechaInicioSql = new Date(asignacion.getFechaInicio().getTime());
            sentenciaInsertar.setDate(1, (java.sql.Date) fechaInicioSql);
            sentenciaInsertar.setString(2, ESTATUS_VIGENTE);
            sentenciaInsertar.setInt(3, asignacion.getIdEstudiante());
            sentenciaInsertar.setInt(4, asignacion.getIdPersonalTutor());

            int filasAfectadas = sentenciaInsertar.executeUpdate();
            if (filasAfectadas > 0) {
                resultado.setError(false);
                resultado.setMensaje("Tutor asignado exitosamente.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al asignar tutor al estudiante.", ex);
        }
        return resultado;
    }

    @Override
    public int contarTutoradosVigentes(int idPersonalTutor) {
        int totalTutorados = ERROR_CONSULTA;
        String consulta = "SELECT COUNT(*) AS total FROM asignacionesTutores "
                + "WHERE idPersonalTutor = ? AND estatus = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idPersonalTutor);
            sentencia.setString(2, ESTATUS_VIGENTE);

            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    totalTutorados = resultados.getInt("total");
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al contar los tutorados vigentes.", excepcion);
        }
        return totalTutorados;
    }
}
