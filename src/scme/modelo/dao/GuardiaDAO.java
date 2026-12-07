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
import scme.dominio.contrato.IGuardiaRepositorio;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.enumeraciones.EstatusAsignacion;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class GuardiaDAO implements IGuardiaRepositorio {

    private static final Logger LOGGER = Logger.getLogger(GuardiaDAO.class.getName());

    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final int COLUMNA_LLAVE_GENERADA = 1;
    private static final int ID_INVALIDO = 0;
    private static final int CONTEO_VACIO = 0;
    private static final int SIN_AREA_ASIGNADA = -1;
    private static final int SIN_EXCLUSION = 0;
    private static final String ESTATUS_GUARDIA_PROGRAMADA = "Programada";
    private static final String ESTATUS_GUARDIA_CANCELADA = "Cancelada";
    private static final String NOMBRE_GUARDIA_POR_DEFECTO = "Guardia Clínica";
    private static final String TABLA_GUARDIAS = "guardias";
    private static final String ACCION_REGISTRAR_GUARDIA = "Registrar Guardias (CU14)";
    private static final String ACCION_MODIFICAR_GUARDIA = "Modificar Guardias (CU16)";

    @Override
    public List<Estudiante> obtenerEstudiantesConAreaVigente() throws BaseDatosException {
        List<Estudiante> estudiantes = new ArrayList<Estudiante>();
        String consulta = "SELECT DISTINCT e.idEstudiante, e.matricula, u.idUsuario, u.nombre, "
                + "u.apellidoPaterno, u.apellidoMaterno, u.correo "
                + "FROM estudiantes e "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN asignacionesAreas aa ON e.idEstudiante = aa.idEstudiante "
                + "WHERE u.idEstatus = ? AND aa.estatus = ? ORDER BY e.matricula ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, EstatusUsuarioEnum.ACTIVO.getIdEstatus());
            sentencia.setString(indiceParametro++, EstatusAsignacion.VIGENTE.getDescripcion());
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
                    estudiantes.add(estudiante);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al cargar estudiantes con área vigente.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO, excepcion);
        }
        return estudiantes;
    }

    @Override
    public int obtenerIdAreaVigenteEstudiante(int idEstudiante) throws BaseDatosException {
        int idArea = SIN_AREA_ASIGNADA;
        String consulta = "SELECT idArea FROM asignacionesAreas "
                + "WHERE idEstudiante = ? AND estatus = ? LIMIT 1";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idEstudiante);
            sentencia.setString(indiceParametro++, EstatusAsignacion.VIGENTE.getDescripcion());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    idArea = resultado.getInt("idArea");
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al obtener área vigente del estudiante.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return idArea;
    }

    @Override
    public boolean existeEmpalmeGuardia(int idEstudiante, String fechaInicio,
            String fechaFin, int idGuardiaExcluir) throws BaseDatosException {
        boolean existeEmpalme = false;
        int idExcluir = (idGuardiaExcluir > SIN_EXCLUSION) ? idGuardiaExcluir : SIN_EXCLUSION;
        String consulta = "SELECT COUNT(idGuardia) AS total FROM guardias "
                + "WHERE idEstudiante = ? AND estatus <> ? AND idGuardia <> ? "
                + "AND fechaInicio < ? AND fechaFin > ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idEstudiante);
            sentencia.setString(indiceParametro++, ESTATUS_GUARDIA_CANCELADA);
            sentencia.setInt(indiceParametro++, idExcluir);
            sentencia.setString(indiceParametro++, fechaFin);
            sentencia.setString(indiceParametro++, fechaInicio);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    existeEmpalme = resultado.getInt("total") > CONTEO_VACIO;
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al validar empalme de guardia clínica.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return existeEmpalme;
    }

    @Override
    public boolean registrarGuardia(Guardia guardia, int idUsuarioEjecutor)
            throws BaseDatosException {
        boolean registroExitoso = false;
        Connection conexion = null;
        String consulta = "INSERT INTO guardias (nombreGuardia, fechaInicio, fechaFin, "
                + "horasProgramadas, descripcion, estatus, idEstudiante, idArea) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
            conexion.setAutoCommit(false);

            String nombreGuardia = (guardia.getNombreGuardia() != null
                    && !guardia.getNombreGuardia().trim().isEmpty())
                    ? guardia.getNombreGuardia().trim()
                    : NOMBRE_GUARDIA_POR_DEFECTO;

            int idGuardiaGenerada = ID_INVALIDO;
            try (PreparedStatement sentenciaGuardia = conexion.prepareStatement(
                    consulta, Statement.RETURN_GENERATED_KEYS)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaGuardia.setString(indiceParametro++, nombreGuardia);
                sentenciaGuardia.setString(indiceParametro++, guardia.getFechaInicio());
                sentenciaGuardia.setString(indiceParametro++, guardia.getFechaFin());
                sentenciaGuardia.setInt(indiceParametro++, guardia.getHorasProgramadas());
                sentenciaGuardia.setString(indiceParametro++, guardia.getDescripcion());
                sentenciaGuardia.setString(indiceParametro++, ESTATUS_GUARDIA_PROGRAMADA);
                sentenciaGuardia.setInt(indiceParametro++, guardia.getIdEstudiante());
                sentenciaGuardia.setInt(indiceParametro++, guardia.getIdArea());
                sentenciaGuardia.executeUpdate();

                try (ResultSet llavesGeneradas = sentenciaGuardia.getGeneratedKeys()) {
                    if (llavesGeneradas.next()) {
                        idGuardiaGenerada = llavesGeneradas.getInt(COLUMNA_LLAVE_GENERADA);
                    } else {
                        throw new SQLException("No se generó el identificador de la guardia.");
                    }
                }
            }

            registrarBitacora(conexion, ACCION_REGISTRAR_GUARDIA, idGuardiaGenerada,
                    "Guardia registrada para estudiante ID " + guardia.getIdEstudiante(),
                    idUsuarioEjecutor);

            conexion.commit();
            registroExitoso = true;
            LOGGER.log(Level.INFO, "Guardia registrada con éxito. ID: {0}", idGuardiaGenerada);
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al registrar guardia clínica.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
        return registroExitoso;
    }

    @Override
    public List<Guardia> obtenerGuardiasRegistradas() throws BaseDatosException {
        List<Guardia> guardias = new ArrayList<Guardia>();
        String consulta = "SELECT g.idGuardia, g.nombreGuardia, g.fechaInicio, g.fechaFin, "
                + "g.horasProgramadas, g.descripcion, g.estatus, g.idEstudiante, "
                + "e.matricula, CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) AS nombreCompleto, g.idArea, a.nombreArea "
                + "FROM guardias g "
                + "INNER JOIN estudiantes e ON g.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN areas a ON g.idArea = a.idArea "
                + "ORDER BY g.fechaInicio DESC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Guardia guardia = new Guardia();
                guardia.setIdGuardia(resultado.getInt("idGuardia"));
                guardia.setNombreGuardia(resultado.getString("nombreGuardia"));
                guardia.setFechaInicio(resultado.getString("fechaInicio"));
                guardia.setFechaFin(resultado.getString("fechaFin"));
                guardia.setHorasProgramadas(resultado.getInt("horasProgramadas"));
                guardia.setDescripcion(resultado.getString("descripcion"));
                guardia.setEstatus(resultado.getString("estatus"));
                guardia.setIdEstudiante(resultado.getInt("idEstudiante"));
                guardia.setMatriculaEstudiante(resultado.getString("matricula"));
                guardia.setNombreEstudiante(resultado.getString("nombreCompleto").trim());
                guardia.setIdArea(resultado.getInt("idArea"));
                guardia.setNombreArea(resultado.getString("nombreArea"));
                guardias.add(guardia);
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al cargar el listado de guardias registradas.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_GUARDIAS, excepcion);
        }
        return guardias;
    }

    @Override
    public boolean modificarGuardia(Guardia guardia, int idUsuarioEjecutor)
            throws BaseDatosException {
        boolean modificacionExitosa = false;
        Connection conexion = null;
        String consulta = "UPDATE guardias SET fechaInicio = ?, fechaFin = ?, "
                + "horasProgramadas = ?, estatus = ? WHERE idGuardia = ?";
        try {
            conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
            conexion.setAutoCommit(false);

            try (PreparedStatement sentenciaActualizar = conexion.prepareStatement(consulta)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaActualizar.setString(indiceParametro++, guardia.getFechaInicio());
                sentenciaActualizar.setString(indiceParametro++, guardia.getFechaFin());
                sentenciaActualizar.setInt(indiceParametro++, guardia.getHorasProgramadas());
                sentenciaActualizar.setString(indiceParametro++, guardia.getEstatus());
                sentenciaActualizar.setInt(indiceParametro++, guardia.getIdGuardia());
                sentenciaActualizar.executeUpdate();
            }

            registrarBitacora(conexion, ACCION_MODIFICAR_GUARDIA, guardia.getIdGuardia(),
                    "Actualización guardia ID " + guardia.getIdGuardia()
                    + " a estado " + guardia.getEstatus(), idUsuarioEjecutor);

            conexion.commit();
            modificacionExitosa = true;
            LOGGER.log(Level.INFO, "Guardia modificada con éxito. ID: {0}", guardia.getIdGuardia());
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al modificar la guardia clínica.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
        return modificacionExitosa;
    }

    private void registrarBitacora(Connection conexion, String accion,
            int idRegistro, String detalle, int idUsuarioEjecutor) throws SQLException {
        String consulta = "INSERT INTO bitacora (accion, tablaAfectada, idRegistroAfectado, "
                + "detalle, idUsuario) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, accion);
            sentencia.setString(indiceParametro++, TABLA_GUARDIAS);
            sentencia.setInt(indiceParametro++, idRegistro);
            sentencia.setString(indiceParametro++, detalle);
            sentencia.setInt(indiceParametro++, idUsuarioEjecutor);
            sentencia.executeUpdate();
        }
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