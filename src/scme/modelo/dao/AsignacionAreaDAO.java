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
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IAsignacionAreaRepositorio;
import scme.dominio.pojo.Area;
import scme.dominio.pojo.AsignacionArea;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.enumeraciones.EstatusAsignacion;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class AsignacionAreaDAO implements IAsignacionAreaRepositorio{
    private static final Logger LOGGER = Logger.getLogger(AsignacionAreaDAO.class.getName());

    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final int COLUMNA_LLAVE_GENERADA = 1;
    private static final int ID_INVALIDO = 0;
    private static final int CONTEO_VACIO = 0;
    private static final String ESTATUS_AREA_ACTIVA = "Activa";
    private static final String TABLA_ASIGNACIONES_AREAS = "asignacionesAreas";
    private static final String ACCION_ASIGNAR_AREA = "Asignar Área Clínica (CU8)";

    @Override
    public List<Estudiante> obtenerEstudiantesActivos() throws BaseDatosException {
        List<Estudiante> estudiantes = new ArrayList<Estudiante>();
        String consulta = "SELECT e.idEstudiante, e.matricula, u.idUsuario, u.nombre, "
                + "u.apellidoPaterno, u.apellidoMaterno, u.correo, e.institucionProcedencia, "
                + "e.idTipoEstudiante, t.tipo "
                + "FROM estudiantes e "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN tiposEstudiante t ON e.idTipoEstudiante = t.idTipoEstudiante "
                + "WHERE u.idEstatus = ? ORDER BY e.matricula ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, EstatusUsuarioEnum.ACTIVO.getIdEstatus());
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Estudiante estudiante = new Estudiante();
                    estudiante.setIdEstudiante(resultado.getInt("idEstudiante"));
                    estudiante.setMatricula(resultado.getString("matricula"));
                    estudiante.setIdUsuario(resultado.getInt("idUsuario"));
                    estudiante.setNombre(resultado.getString("nombre"));
                    estudiante.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                    estudiante.setApellidoMaterno(resultado.getString("apellidoMaterno"));
                    estudiante.setCorreo(resultado.getString("correo"));
                    estudiante.setInstitucionProcedencia(resultado.getString("institucionProcedencia"));
                    estudiante.setIdTipoEstudiante(resultado.getInt("idTipoEstudiante"));
                    estudiante.setTipoEstudiante(resultado.getString("tipo"));
                    estudiantes.add(estudiante);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al cargar los estudiantes activos.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO, excepcion);
        }
        return estudiantes;
    }

    @Override
    public List<Area> obtenerAreasActivas() throws BaseDatosException {
        List<Area> areas = new ArrayList<Area>();
        String consulta = "SELECT idArea, nombreArea, descripcion, capacidadMaxima, estatus "
                + "FROM areas WHERE estatus = ? ORDER BY nombreArea ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, ESTATUS_AREA_ACTIVA);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Area area = new Area();
                    area.setIdArea(resultado.getInt("idArea"));
                    area.setNombreArea(resultado.getString("nombreArea"));
                    area.setDescripcion(resultado.getString("descripcion"));
                    area.setCapacidadMaxima(resultado.getInt("capacidadMaxima"));
                    area.setEstatus(resultado.getString("estatus"));
                    areas.add(area);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al cargar las áreas clínicas activas.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO, excepcion);
        }
        return areas;
    }

    @Override
    public int contarEstudiantesEnArea(int idArea) throws BaseDatosException {
        int totalEstudiantes = CONTEO_VACIO;
        String consulta = "SELECT COUNT(idAsignacionArea) AS total FROM asignacionesAreas "
                + "WHERE idArea = ? AND estatus = ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idArea);
            sentencia.setString(indiceParametro++, EstatusAsignacion.VIGENTE.getDescripcion());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    totalEstudiantes = resultado.getInt("total");
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al consultar capacidad ocupada del área.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return totalEstudiantes;
    }

    @Override
    public boolean tieneAsignacionEnPeriodo(int idEstudiante, String periodo)
            throws BaseDatosException {
        boolean tieneAsignacion = false;
        String consulta = "SELECT COUNT(idAsignacionArea) AS total FROM asignacionesAreas "
                + "WHERE idEstudiante = ? AND LOWER(periodo) = LOWER(?) AND estatus = ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idEstudiante);
            sentencia.setString(indiceParametro++, periodo.trim());
            sentencia.setString(indiceParametro++, EstatusAsignacion.VIGENTE.getDescripcion());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    tieneAsignacion = resultado.getInt("total") > CONTEO_VACIO;
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al verificar asignación del estudiante en el periodo.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return tieneAsignacion;
    }

    @Override
    public boolean asignarAreaEstudiante(AsignacionArea asignacion, int idUsuarioEjecutor)
            throws BaseDatosException {
        boolean asignacionExitosa = false;
        Connection conexion = null;
        String consultaConcluir = "UPDATE asignacionesAreas SET estatus = ?, fechaFin = ? "
                + "WHERE idEstudiante = ? AND estatus = ?";
        String consultaInsertar = "INSERT INTO asignacionesAreas (periodo, fechaInicio, estatus, "
                + "idEstudiante, idArea) VALUES (?, ?, ?, ?, ?)";
        String consultaBitacora = "INSERT INTO bitacora (accion, tablaAfectada, "
                + "idRegistroAfectado, detalle, idUsuario) VALUES (?, ?, ?, ?, ?)";
        try {
            conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
            conexion.setAutoCommit(false);

            try (PreparedStatement sentenciaConcluir = conexion.prepareStatement(consultaConcluir)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaConcluir.setString(indiceParametro++,
                        EstatusAsignacion.CONCLUIDA.getDescripcion());
                sentenciaConcluir.setString(indiceParametro++, asignacion.getFechaInicio());
                sentenciaConcluir.setInt(indiceParametro++, asignacion.getIdEstudiante());
                sentenciaConcluir.setString(indiceParametro++,
                        EstatusAsignacion.VIGENTE.getDescripcion());
                sentenciaConcluir.executeUpdate();
            }

            int idAsignacionGenerada = ID_INVALIDO;
            try (PreparedStatement sentenciaInsertar = conexion.prepareStatement(
                    consultaInsertar, Statement.RETURN_GENERATED_KEYS)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaInsertar.setString(indiceParametro++, asignacion.getPeriodo().trim());
                sentenciaInsertar.setString(indiceParametro++, asignacion.getFechaInicio());
                sentenciaInsertar.setString(indiceParametro++,
                        EstatusAsignacion.VIGENTE.getDescripcion());
                sentenciaInsertar.setInt(indiceParametro++, asignacion.getIdEstudiante());
                sentenciaInsertar.setInt(indiceParametro++, asignacion.getIdArea());
                sentenciaInsertar.executeUpdate();

                try (ResultSet llavesGeneradas = sentenciaInsertar.getGeneratedKeys()) {
                    if (llavesGeneradas.next()) {
                        idAsignacionGenerada = llavesGeneradas.getInt(COLUMNA_LLAVE_GENERADA);
                    } else {
                        throw new SQLException("No se generó identificador para la asignación de área.");
                    }
                }
            }

            try (PreparedStatement sentenciaBitacora = conexion.prepareStatement(consultaBitacora)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaBitacora.setString(indiceParametro++, ACCION_ASIGNAR_AREA);
                sentenciaBitacora.setString(indiceParametro++, TABLA_ASIGNACIONES_AREAS);
                sentenciaBitacora.setInt(indiceParametro++, idAsignacionGenerada);
                sentenciaBitacora.setString(indiceParametro++,
                        "Asignación estudiante ID " + asignacion.getIdEstudiante()
                        + " al área ID " + asignacion.getIdArea()
                        + " (" + asignacion.getPeriodo() + ")");
                sentenciaBitacora.setInt(indiceParametro++, idUsuarioEjecutor);
                sentenciaBitacora.executeUpdate();
            }

            conexion.commit();
            asignacionExitosa = true;
            LOGGER.log(Level.INFO, "Área asignada con éxito. ID asignación: {0}", idAsignacionGenerada);
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al registrar la asignación de área clínica.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
        return asignacionExitosa;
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
}
