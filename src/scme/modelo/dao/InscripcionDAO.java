/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IInscripcionRepositorio;
import scme.dominio.pojo.Inscripcion;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusInscripcion;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class InscripcionDAO implements IInscripcionRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(InscripcionDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final String LOG_ERROR_CALIFICACION = "Error al asignar la calificación "
            + "final en la base de datos.";
    private static final String LOG_ERROR_CONSULTA = "Error al consultar las inscripciones del curso.";
    private static final String LOG_ERROR_CONSULTA_USUARIO = "Error al consultar las "
            + "inscripciones del usuario.";

    @Override
    public OperacionResultado asignarCalificacion(int idInscripcion,Double calificacionFinal, String estatus) 
    throws BaseDatosException {
        
        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_ASIGNAR_CALIFICACION);
        
        String consultaCalificacion = "UPDATE inscripciones SET calificacionFinal = ?, "
                + "estatus = ? WHERE idInscripcion = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consultaCalificacion)) {

            sentencia.setDouble(1, calificacionFinal);
            sentencia.setString(2, estatus);
            sentencia.setInt(3, idInscripcion);

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > SIN_FILAS) {
                resultado.setError(false);
                resultado.setMensaje(ConstantesMensajesSistema.CALIFICACION_ASIGNADA);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CALIFICACION, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) throws BaseDatosException {
        
        List<Inscripcion> inscripciones = new ArrayList<>();
        
        String consultaInscripciones = "SELECT i.idInscripcion, i.fechaInscripcion, i.calificacionFinal, "
                + "i.estatus, i.idEstudiante, i.idCurso, e.matricula AS matriculaEstudiante, "
                + "CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', IFNULL(u.apellidoMaterno, ' '))"
                + " AS nombreEstudiante FROM inscripciones i "
                + "INNER JOIN estudiantes e ON i.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "WHERE i.idCurso = ? AND u.idEstatus = ? "
                + "ORDER BY u.apellidoPaterno, u.apellidoMaterno, u.nombre";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consultaInscripciones)) {

            sentencia.setInt(1, idCurso);
            sentencia.setInt(2, EstatusUsuarioEnum.ACTIVO.getIdEstatus());
            
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                   inscripciones.add(mapearInscripcion(resultados));
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CONSULTA, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return inscripciones;
    }
    
    private Inscripcion mapearInscripcion(ResultSet resultados) throws SQLException {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setIdInscripcion(resultados.getInt("idInscripcion"));
        inscripcion.setFechaInscripcion(resultados.getTimestamp("fechaInscripcion"));
        double calificacion = resultados.getDouble("calificacionFinal");
        if (!resultados.wasNull()) {
            inscripcion.setCalificacionFinal(calificacion);
        }
        inscripcion.setEstatus(resultados.getString("estatus"));
        inscripcion.setIdEstudiante(resultados.getInt("idEstudiante"));
        inscripcion.setIdCurso(resultados.getInt("idCurso"));
        inscripcion.setMatriculaEstudiante(resultados.getString("matriculaEstudiante"));
        inscripcion.setNombreEstudiante(resultados.getString("nombreEstudiante").trim());
        return inscripcion;
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorUsuario(int idUsuario) throws BaseDatosException {
        List<Inscripcion> inscripcionesUsuario = new ArrayList<>();
        
        String consultaInscripciones = "SELECT i.idInscripcion, i.fechaInscripcion, "
                + "i.calificacionFinal, i.estatus, i.idEstudiante, i.idCurso, e.matricula AS "
                + "matriculaEstudiante, CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) AS nombreEstudiante, cur.nombreCurso "
                + "FROM inscripciones i INNER JOIN estudiantes e ON i.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN cursos cur ON i.idCurso = cur.idCurso "
                + "WHERE u.idUsuario = ? AND i.calificacionFinal IS NOT NULL "
                + "AND i.estatus = ? ORDER BY cur.nombreCurso ASC";
        
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
                PreparedStatement sentencia = conexion.prepareStatement(consultaInscripciones)) {
            
            sentencia.setInt(1, idUsuario);
            sentencia.setString(2, EstatusInscripcion.APROBADO.getDescripcion());
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    Inscripcion inscripcion = mapearInscripcion(resultados);
                    inscripcion.setNombreCurso(resultados.getString("nombreCurso"));
                    inscripcionesUsuario.add(inscripcion);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CONSULTA_USUARIO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        
        return inscripcionesUsuario;
    }
}
