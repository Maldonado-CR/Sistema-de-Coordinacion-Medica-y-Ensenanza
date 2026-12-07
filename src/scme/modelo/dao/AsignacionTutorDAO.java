/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IAsignacionTutorRepositorio;
import scme.dominio.pojo.AsignacionTutor;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusAsignacion;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class AsignacionTutorDAO implements IAsignacionTutorRepositorio {

    private static final Logger LOGGER = Logger.getLogger(AsignacionTutorDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final String COLUMNA_TOTAL = "total";
    private static final String LOG_ERROR_ASIGNACION = "Error al asignar tutor al "
            + "estudiante en la base de datos";
    private static final String LOG_ERROR_CONTAR_TUTORADOS = "Error al contar los tutorados "
            + "vigentes del tutor.";
    private static final String LOG_ERROR_ROLLBACK = "Error al revertir la transacción "
            + "de asignación de tutor.";

    @Override
    public OperacionResultado asignarTutor(AsignacionTutor asignacion) throws BaseDatosException {

        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_ASIGNAR_TUTOR);

        String consultaCerrarPrevia = "UPDATE asignacionesTutores SET estatus = ?, "
                + "fechaFin = CURDATE() WHERE idEstudiante = ? AND estatus = ?";

        String consultaInsertar = "INSERT INTO asignacionesTutores (fechaInicio, estatus, "
                + "idEstudiante, idPersonalTutor) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos()) {
            conexion.setAutoCommit(false);

            try (PreparedStatement sentenciaCerrar = conexion.prepareStatement(consultaCerrarPrevia); 
                    PreparedStatement sentenciaInsertar = conexion.prepareStatement(consultaInsertar)) {

                sentenciaCerrar.setString(1, EstatusAsignacion.CONCLUIDA.getDescripcion());
                sentenciaCerrar.setInt(2, asignacion.getIdEstudiante());
                sentenciaCerrar.setString(3, EstatusAsignacion.VIGENTE.getDescripcion());
                sentenciaCerrar.executeUpdate();

                sentenciaInsertar.setDate(1, new Date(asignacion.getFechaInicio().getTime()));
                sentenciaInsertar.setString(2, EstatusAsignacion.VIGENTE.getDescripcion());
                sentenciaInsertar.setInt(3, asignacion.getIdEstudiante());
                sentenciaInsertar.setInt(4, asignacion.getIdPersonalTutor());

                int filasAfectadas = sentenciaInsertar.executeUpdate();
                if (filasAfectadas > SIN_FILAS) {
                    conexion.commit();
                    resultado.setError(false);
                    resultado.setMensaje(ConstantesMensajesSistema.TUTOR_ASIGNADO);
                } else {
                    conexion.rollback();
                }
            } catch (SQLException ex) {
                try {
                    conexion.rollback();
                } catch (SQLException exRollback) {
                    LOGGER.log(Level.SEVERE, LOG_ERROR_ROLLBACK, exRollback);
                }
                LOGGER.log(Level.SEVERE, LOG_ERROR_ASIGNACION, ex);
                throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_ASIGNACION, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);

        }
        return resultado;
    }

    @Override
    public int contarTutoradosVigentes(int idPersonalTutor) throws BaseDatosException {

        int totalTutorados = SIN_FILAS;

        String consultaTutorados = "SELECT COUNT(*) AS total FROM asignacionesTutores "
                + "WHERE idPersonalTutor = ? AND estatus = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos(); 
                PreparedStatement sentencia = conexion.prepareStatement(consultaTutorados)) {

            sentencia.setInt(1, idPersonalTutor);
            sentencia.setString(2, EstatusAsignacion.VIGENTE.getDescripcion());

            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    totalTutorados = resultados.getInt(COLUMNA_TOTAL);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CONTAR_TUTORADOS, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return totalTutorados;
    }
}
