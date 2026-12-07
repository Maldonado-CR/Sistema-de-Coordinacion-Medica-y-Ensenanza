/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.ICursoRepositorio;
import scme.dominio.pojo.Curso;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class CursoDAO implements ICursoRepositorio {

    private static final Logger LOGGER = Logger.getLogger(CursoDAO.class.getName());

    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final int COLUMNA_LLAVE_GENERADA = 1;
    private static final int ID_INVALIDO = 0;
    private static final int CONTEO_VACIO = 0;
    private static final int DIVISOR_CLAVE_CURSO = 100000;
    private static final String PREFIJO_CLAVE_CURSO = "CUR-";
    private static final String TABLA_CURSOS = "cursos";
    private static final String ACCION_REGISTRAR_CURSO = "Registrar Curso (CU10)";

    @Override
    public boolean existeCursoEnPeriodo(String nombreCurso, String periodo)
            throws BaseDatosException {
        boolean existeCurso = false;
        String consulta = "SELECT COUNT(idCurso) AS total FROM cursos "
                + "WHERE LOWER(nombreCurso) = LOWER(?) AND LOWER(periodo) = LOWER(?)";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, nombreCurso.trim());
            sentencia.setString(indiceParametro++, periodo.trim());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    existeCurso = resultado.getInt("total") > CONTEO_VACIO;
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al verificar duplicidad de curso en periodo.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return existeCurso;
    }

    @Override
    public int contarCursosPorPeriodo(String periodo) throws BaseDatosException {
        int totalCursos = CONTEO_VACIO;
        String consulta = "SELECT COUNT(idCurso) AS total FROM cursos "
                + "WHERE LOWER(periodo) = LOWER(?)";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, periodo.trim());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    totalCursos = resultado.getInt("total");
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al contar cursos registrados en el periodo.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return totalCursos;
    }

    @Override
    public boolean registrarCurso(Curso curso, int idUsuarioEjecutor) throws BaseDatosException {
        boolean registroExitoso = false;
        Connection conexion = null;
        String consultaCurso = "INSERT INTO cursos (claveCurso, nombreCurso, descripcion, "
                + "horario, periodo, cupoMaximo, estatus, idPersonalTutor) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String consultaBitacora = "INSERT INTO bitacora (accion, tablaAfectada, "
                + "idRegistroAfectado, detalle, idUsuario) VALUES (?, ?, ?, ?, ?)";
        try {
            conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
            conexion.setAutoCommit(false);

            String claveGenerada = (curso.getClaveCurso() != null && !curso.getClaveCurso().trim().isEmpty())
                    ? curso.getClaveCurso().trim()
                    : PREFIJO_CLAVE_CURSO + (System.currentTimeMillis() % DIVISOR_CLAVE_CURSO);

            int idCursoGenerado = ID_INVALIDO;
            try (PreparedStatement sentenciaCurso = conexion.prepareStatement(
                    consultaCurso, Statement.RETURN_GENERATED_KEYS)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaCurso.setString(indiceParametro++, claveGenerada);
                sentenciaCurso.setString(indiceParametro++, curso.getNombreCurso().trim());
                sentenciaCurso.setString(indiceParametro++, curso.getDescripcion());
                sentenciaCurso.setString(indiceParametro++, curso.getHorario());
                sentenciaCurso.setString(indiceParametro++, curso.getPeriodo().trim());
                sentenciaCurso.setInt(indiceParametro++, curso.getCupoMaximo());
                sentenciaCurso.setString(indiceParametro++, curso.getEstatus());

                Integer idTutor = curso.getIdPersonalTutor();
                if (idTutor != null && idTutor > ID_INVALIDO) {
                    sentenciaCurso.setInt(indiceParametro++, idTutor);
                } else {
                    sentenciaCurso.setNull(indiceParametro++, Types.INTEGER);
                }
                sentenciaCurso.executeUpdate();

                try (ResultSet llavesGeneradas = sentenciaCurso.getGeneratedKeys()) {
                    if (llavesGeneradas.next()) {
                        idCursoGenerado = llavesGeneradas.getInt(COLUMNA_LLAVE_GENERADA);
                    } else {
                        throw new SQLException("No se generó el identificador del curso.");
                    }
                }
            }

            try (PreparedStatement sentenciaBitacora = conexion.prepareStatement(consultaBitacora)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaBitacora.setString(indiceParametro++, ACCION_REGISTRAR_CURSO);
                sentenciaBitacora.setString(indiceParametro++, TABLA_CURSOS);
                sentenciaBitacora.setInt(indiceParametro++, idCursoGenerado);
                sentenciaBitacora.setString(indiceParametro++,
                        "Registro de curso: " + curso.getNombreCurso());
                sentenciaBitacora.setInt(indiceParametro++, idUsuarioEjecutor);
                sentenciaBitacora.executeUpdate();
            }

            conexion.commit();
            registroExitoso = true;
            LOGGER.log(Level.INFO, "Curso registrado exitosamente con ID: {0}", idCursoGenerado);
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al registrar el curso en base de datos.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
        return registroExitoso;
    }

    private void revertirTransaccion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException excepcionRollback) {
                LOGGER.log(Level.SEVERE, "Error al revertir la transacción.", excepcionRollback);
            }
        }
    }

    private void cerrarConexionSilenciosamente(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.setAutoCommit(true);
                conexion.close();
            } catch (SQLException excepcionCierre) {
                LOGGER.log(Level.WARNING, "No se pudo cerrar la conexión correctamente.", excepcionCierre);
            }
        }
    }

    @Override
    public List<Curso> obtenerCursosActivos() throws BaseDatosException {
        List<Curso> cursos = new ArrayList<>();
        String consulta = "SELECT idCurso, claveCurso, nombreCurso, "
                + "descripcion, horario, periodo, cupoMaximo, estatus, "
                + "idPersonalTutor FROM cursos ORDER BY nombreCurso ASC";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Curso curso = new Curso();
                curso.setIdCurso(resultado.getInt("idCurso"));
                curso.setClaveCurso(resultado.getString("claveCurso"));
                curso.setNombreCurso(resultado.getString("nombreCurso"));
                curso.setDescripcion(resultado.getString("descripcion"));
                curso.setHorario(resultado.getString("horario"));
                curso.setPeriodo(resultado.getString("periodo"));
                curso.setCupoMaximo(resultado.getInt("cupoMaximo"));
                curso.setEstatus(resultado.getString("estatus"));
                curso.setIdPersonalTutor(
                        (Integer) resultado.getObject("idPersonalTutor"));
                cursos.add(curso);
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_CARGAR_CATALOGOS,
                    excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS,
                    excepcion);
        }
        return cursos;
    }
}