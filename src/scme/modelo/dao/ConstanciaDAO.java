/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IConstanciaRepositorio;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusConstancia;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class ConstanciaDAO implements IConstanciaRepositorio {

    private static final Logger LOGGER = Logger.getLogger(ConstanciaDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final String LOG_ERROR_REGISTRO = "Error al registrar la constancia "
            + "en la base de datos.";
    private static final String LOG_ERROR_VALIDACION = "Error al validar la constancia "
            + "en la base de datos.";
    private static final String LOG_ERROR_CONSULTA = "Error al consultar las constancias.";
    private static final String COLUMNA_TOTAL = "total";
    private static final String LOG_ERROR_EXISTENCIA = "Error al verificar si existe constancia "
            + "para la inscripción.";

    @Override
    public OperacionResultado registrarConstancia(Constancia constancia) throws BaseDatosException {

        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_REGISTRAR_CONSTANCIA);

        String consultaConstancia = "INSERT INTO constancias (nombreArchivo, rutaArchivo, fechaCarga, "
                + "estatusValidacion, idInscripcion) VALUES (?, ?, NOW(), ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos(); 
                PreparedStatement sentencia = conexion.prepareStatement(consultaConstancia)) {

            sentencia.setString(1, constancia.getNombreArchivo());
            sentencia.setString(2, constancia.getRutaArchivo());
            sentencia.setString(3, EstatusConstancia.PENDIENTE.getDescripcion());
            sentencia.setInt(4, constancia.getIdInscripcion());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > SIN_FILAS) {
                resultado.setError(false);
                resultado.setMensaje(ConstantesMensajesSistema.CONSTANCIA_REGISTRADA);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }

    @Override
    public OperacionResultado validarConstancia(Constancia constancia) throws BaseDatosException {

        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_VALIDAR_CONSTANCIA);

        String consulta = "UPDATE constancias SET estatusValidacion = ?, comentarios = ?, "
                + "fechaRevision = NOW(), idUsuarioRevisor = ? WHERE idConstancia = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos(); 
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, constancia.getEstatusValidacion());
            if (constancia.getComentarios() != null) {
                sentencia.setString(2, constancia.getComentarios());
            } else {
                sentencia.setNull(2, Types.VARCHAR);
            }

            sentencia.setInt(3, constancia.getIdUsuarioRevisor());
            sentencia.setInt(4, constancia.getIdConstancia());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > SIN_FILAS) {
                resultado.setError(false);
                resultado.setMensaje(ConstantesMensajesSistema.CONSTANCIA_VALIDADA);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_VALIDACION, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }

    @Override
    public List<Constancia> obtenerConstanciasPorEstatus(String estatus) throws BaseDatosException {

        List<Constancia> constanciasPorEstatus = new ArrayList<>();

        String consultaConstancias = "SELECT c.idConstancia, c.nombreArchivo, c.rutaArchivo, "
                + "c.fechaCarga, c.estatusValidacion, c.comentarios, c.fechaRevision, "
                + "c.idInscripcion, c.idUsuarioRevisor, CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, ' ')) AS nombreEstudiante, u.correo AS correoEstudiante, "
                + "cur.nombreCurso FROM constancias c "
                + "INNER JOIN inscripciones i ON c.idInscripcion = i.idInscripcion "
                + "INNER JOIN estudiantes e ON i.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN cursos cur ON i.idCurso = cur.idCurso "
                + "WHERE c.estatusValidacion = ? ORDER BY c.fechaCarga DESC";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos(); 
                PreparedStatement sentencia = conexion.prepareStatement(consultaConstancias)) {

            sentencia.setString(1, estatus);
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    constanciasPorEstatus.add(mapearConstancia(resultados));
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CONSULTA, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return constanciasPorEstatus;
    }

    private Constancia mapearConstancia(ResultSet resultados) throws SQLException {

        Constancia constancia = new Constancia();
        constancia.setIdConstancia(resultados.getInt("idConstancia"));
        constancia.setNombreArchivo(resultados.getString("nombreArchivo"));
        constancia.setRutaArchivo(resultados.getString("rutaArchivo"));
        constancia.setFechaCarga(resultados.getTimestamp("fechaCarga"));
        constancia.setEstatusValidacion(resultados.getString("estatusValidacion"));
        constancia.setComentarios(resultados.getString("comentarios"));
        constancia.setFechaRevision(resultados.getTimestamp("fechaRevision"));
        constancia.setIdInscripcion(resultados.getInt("idInscripcion"));
        int idRevisor = resultados.getInt("idUsuarioRevisor");
        if (!resultados.wasNull()) {
            constancia.setIdUsuarioRevisor(idRevisor);
        }
        constancia.setNombreEstudiante(resultados.getString("nombreEstudiante").trim());
        constancia.setCorreoEstudiante(resultados.getString("correoEstudiante"));
        constancia.setNombreCurso(resultados.getString("nombreCurso"));
        return constancia;
    }

    @Override
    public List<Constancia> obtenerTodasLasConstancias() throws BaseDatosException {
        
        List<Constancia> constancias = new ArrayList<>();

        String consultaConstanciasTodas = "SELECT c.idConstancia, c.nombreArchivo, c.rutaArchivo, "
                + "c.fechaCarga, c.estatusValidacion, c.comentarios, c.fechaRevision, "
                + "c.idInscripcion, c.idUsuarioRevisor, CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, ' ')) AS nombreEstudiante, u.correo AS correoEstudiante, "
                + "cur.nombreCurso FROM constancias c "
                + "INNER JOIN inscripciones i ON c.idInscripcion = i.idInscripcion "
                + "INNER JOIN estudiantes e ON i.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN cursos cur ON i.idCurso = cur.idCurso "
                + "ORDER BY c.fechaCarga DESC";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos(); 
                PreparedStatement sentencia = conexion.prepareStatement(consultaConstanciasTodas);
                ResultSet resultados = sentencia.executeQuery()) {

                while (resultados.next()) {
                    constancias.add(mapearConstancia(resultados));
                }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CONSULTA, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return constancias;
    }

    @Override
    public boolean existeConstanciaPorInscripcion(int idInscripcion) throws BaseDatosException {
        boolean existeConstancia = false;
        
        String consultaConstancia = "SELECT COUNT(*) AS total FROM constancias "
                + "WHERE idInscripcion = ? AND estatusValidacion IN (?, ?)";
        
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
                PreparedStatement sentencia = conexion.prepareStatement(consultaConstancia)) {
            
            sentencia.setInt(1, idInscripcion);
            sentencia.setString(2, EstatusConstancia.PENDIENTE.getDescripcion());
            sentencia.setString(3, EstatusConstancia.APROBADA.getDescripcion());
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    existeConstancia = resultados.getInt(COLUMNA_TOTAL) > SIN_FILAS;
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_EXISTENCIA, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        
        return existeConstancia;
    }
}
