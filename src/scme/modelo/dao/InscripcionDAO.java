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
import scme.modelo.ConexionBaseDatos;

/**
 *
 * @author Maria Jose
 */
public class InscripcionDAO implements IInscripcionRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(InscripcionDAO.class.getName());

    @Override
    public OperacionResultado asignarCalificacion(int idInscripcion,
            Double calificacionFinal) {
        OperacionResultado resultado = new OperacionResultado(true,
                "Error de conexión a la base de datos, intente más tarde.");
        String consulta = "UPDATE inscripciones SET calificacionFinal = ? "
                + "WHERE idInscripcion = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setDouble(1, calificacionFinal);
            sentencia.setInt(2, idInscripcion);

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                resultado.setError(false);
                resultado.setMensaje("Calificación guardada exitosamente.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al asignar la calificación final.", ex);
        }
        return resultado;
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso) {
        List<Inscripcion> inscripciones = new ArrayList<>();
        
        String consulta = "SELECT idInscripcion, fechaInscripcion, calificacionFinal, "
                + "estatus, idEstudiante, idCurso FROM inscripciones WHERE idCurso = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idCurso);
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    Inscripcion inscripcion = new Inscripcion();
                    inscripcion.setIdInscripcion(resultados.getInt("idInscripcion"));
                    inscripcion.setFechaInscripcion(
                            resultados.getTimestamp("fechaInscripcion"));
                    double calificacion =
                            resultados.getDouble("calificacionFinal");
                    
                    if (!resultados.wasNull()) {
                        inscripcion.setCalificacionFinal(calificacion);
                    }
                    inscripcion.setEstatus(resultados.getString("estatus"));
                    inscripcion.setIdEstudiante(resultados.getInt("idEstudiante"));
                    inscripcion.setIdCurso(resultados.getInt("idCurso"));
                    inscripciones.add(inscripcion);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al consultar las inscripciones del curso.",
                    excepcion);
        }
        return inscripciones;
    }
}
