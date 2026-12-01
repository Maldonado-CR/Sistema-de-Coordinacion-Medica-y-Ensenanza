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
import scme.dominio.contrato.IPersonalRepositorio;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.Rol;
import scme.dominio.pojo.UsuarioEstatus;
import scme.modelo.ConexionBaseDatos;

/**
 *
 * @author cinth
 */
public class PersonalDAO implements IPersonalRepositorio{
    private static final Logger LOGGER = Logger.getLogger(PersonalDAO.class.getName());

    private static final int ROL_ESTUDIANTE = 1;
    private static final int ESTATUS_ACTIVO = 1;
    private static final int SIN_EXCLUSION = 0;
    private static final String PREFIJO_EMPLEADO = "EMP-";
    private static final String PUESTO_POR_DEFECTO = "Personal de Enseñanza";
    private static final String TABLA_PERSONAL = "personal";
    private static final String ACCION_REGISTRO = "Registrar Personal";
    private static final String ACCION_MODIFICACION = "Modificar Personal";
    private static final int VALOR_INICIAL_PARAMETRO = 1;


    @Override
    public List<Rol> obtenerRolesPersonal() {
        List<Rol> roles = new ArrayList<Rol>();
        String consulta = "SELECT idRol, rol FROM roles WHERE idRol <> ? ORDER BY rol ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, ROL_ESTUDIANTE);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Rol rol = new Rol();
                    rol.setIdRol(resultado.getInt("idRol"));
                    rol.setRol(resultado.getString("rol"));
                    roles.add(rol);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al consultar el catálogo de roles de personal.", excepcion);
            throw new RuntimeException("Error al cargar los datos del formulario, inténtelo más tarde.", excepcion);
        }
        return roles;
    }

    @Override
    public List<UsuarioEstatus> obtenerEstatusUsuario() {
        List<UsuarioEstatus> estatusUsuarios = new ArrayList<UsuarioEstatus>();
        String consulta = "SELECT idEstatus, estatus FROM estatusUsuario ORDER BY idEstatus ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                UsuarioEstatus estatus = new UsuarioEstatus();
                estatus.setIdEstatus(resultado.getInt("idEstatus"));
                estatus.setEstatus(resultado.getString("estatus"));
                estatusUsuarios.add(estatus);
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al consultar el catálogo de estatus de usuario.", excepcion);
            throw new RuntimeException("Error al cargar los catálogos del sistema.", excepcion);
        }
        return estatusUsuarios;
    }

    @Override
    public boolean existeCorreo(String correo, int idUsuarioExcluir) {
        int idExcluir = (idUsuarioExcluir > SIN_EXCLUSION) ? idUsuarioExcluir : SIN_EXCLUSION;
        String consulta = "SELECT COUNT(idUsuario) AS total FROM usuarios "
                + "WHERE correo = ? AND idUsuario <> ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, correo);
            sentencia.setInt(indiceParametro++, idExcluir);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("total") > 0;
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al validar duplicidad de correo electrónico.", excepcion);
            throw new RuntimeException("Error de conexión a la base de datos.", excepcion);
        }
        return false;
    }

    @Override
    public boolean registrarPersonal(Personal personal, int idUsuarioEjecutor) {
        Connection conexion = null;
        try {
            conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
            conexion.setAutoCommit(false);

            int idUsuarioGenerado = insertarUsuario(conexion, personal);
            String numeroEmpleado = (personal.getNoPersonal() != null && !personal.getNoPersonal().trim().isEmpty())
                    ? personal.getNoPersonal().trim()
                    : PREFIJO_EMPLEADO + idUsuarioGenerado;
            String puestoAsignado = (personal.getPuesto() != null && !personal.getPuesto().trim().isEmpty())
                    ? personal.getPuesto().trim()
                    : PUESTO_POR_DEFECTO;

            int idPersonalGenerado = insertarPerfilPersonal(conexion, personal,
                    numeroEmpleado, puestoAsignado, idUsuarioGenerado);

            registrarBitacora(conexion, ACCION_REGISTRO, idPersonalGenerado,
                    "Alta de personal: " + personal.getCorreo(), idUsuarioEjecutor);

            conexion.commit();
            LOGGER.log(Level.INFO, "Personal registrado exitosamente con ID: {0}", idPersonalGenerado);
            return true;
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al registrar nuevo personal en base de datos.", excepcion);
            throw new RuntimeException("Error de conexión a la base de datos.", excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
    }

    @Override
    public Personal buscarPersonalPorCriterio(String criterio) {
        Personal personal = null;
        String patronBusqueda = "%" + criterio.trim() + "%";
        String consulta = "SELECT p.idPersonal, p.noPersonal, p.puesto, p.especialidad, "
                + "p.cupoTutorados, p.disponible, p.fechaContratacion, u.idUsuario, u.nombre, "
                + "u.apellidoPaterno, u.apellidoMaterno, u.correo, u.idRol, r.rol, "
                + "u.idEstatus, e.estatus "
                + "FROM personal p "
                + "INNER JOIN usuarios u ON p.idUsuario = u.idUsuario "
                + "INNER JOIN roles r ON u.idRol = r.idRol "
                + "INNER JOIN estatusUsuario e ON u.idEstatus = e.idEstatus "
                + "WHERE u.correo LIKE ? OR CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) LIKE ? LIMIT 1";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, patronBusqueda);
            sentencia.setString(indiceParametro++, patronBusqueda);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    personal = mapearPersonal(resultado);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al buscar miembro del personal.", excepcion);
            throw new RuntimeException("Error de conexión a la base de datos.", excepcion);
        }
        return personal;
    }

    @Override
    public boolean modificarPersonal(Personal personal, int idUsuarioEjecutor) {
        Connection conexion = null;
        String consultaUsuario = "UPDATE usuarios SET nombre = ?, apellidoPaterno = ?, "
                + "apellidoMaterno = ?, correo = ?, idRol = ?, idEstatus = ? "
                + "WHERE idUsuario = ?";
        String consultaPersonal = "UPDATE personal SET puesto = ? WHERE idPersonal = ?";
        try {
            conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
            conexion.setAutoCommit(false);

            try (PreparedStatement sentenciaUsuario = conexion.prepareStatement(consultaUsuario)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                sentenciaUsuario.setString(indiceParametro++, personal.getNombre());
                sentenciaUsuario.setString(indiceParametro++, personal.getApellidoPaterno());
                sentenciaUsuario.setString(indiceParametro++, personal.getApellidoMaterno());
                sentenciaUsuario.setString(indiceParametro++, personal.getCorreo());
                sentenciaUsuario.setInt(indiceParametro++, personal.getIdRol());
                sentenciaUsuario.setInt(indiceParametro++, personal.getIdEstatus());
                sentenciaUsuario.setInt(indiceParametro++, personal.getIdUsuario());
                sentenciaUsuario.executeUpdate();
            }

            if (personal.getPuesto() != null && !personal.getPuesto().trim().isEmpty()) {
                try (PreparedStatement sentenciaPersonal = conexion.prepareStatement(consultaPersonal)) {
                    int indiceParametro = VALOR_INICIAL_PARAMETRO;
                    sentenciaPersonal.setString(indiceParametro++, personal.getPuesto());
                    sentenciaPersonal.setInt(indiceParametro++, personal.getIdPersonal());
                    sentenciaPersonal.executeUpdate();
                }
            }

            registrarBitacora(conexion, ACCION_MODIFICACION, personal.getIdPersonal(),
                    "Actualización de datos para: " + personal.getCorreo(), idUsuarioEjecutor);

            conexion.commit();
            LOGGER.log(Level.INFO, "Datos del personal actualizados para ID: {0}", personal.getIdPersonal());
            return true;
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al modificar datos del personal.", excepcion);
            throw new RuntimeException("Error de conexión a la base de datos.", excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
    }

    private int insertarUsuario(Connection conexion, Personal personal) throws SQLException {
        String consulta = "INSERT INTO usuarios (nombre, apellidoPaterno, apellidoMaterno, "
                + "correo, password, idRol, idEstatus) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(
                consulta, Statement.RETURN_GENERATED_KEYS)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, personal.getNombre());
            sentencia.setString(indiceParametro++, personal.getApellidoPaterno());
            sentencia.setString(indiceParametro++, personal.getApellidoMaterno());
            sentencia.setString(indiceParametro++, personal.getCorreo());
            sentencia.setString(indiceParametro++, personal.getPassword());
            sentencia.setInt(indiceParametro++, personal.getIdRol());
            sentencia.setInt(indiceParametro++, ESTATUS_ACTIVO);
            sentencia.executeUpdate();

            try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                if (llavesGeneradas.next()) {
                    return llavesGeneradas.getInt(1);
                }
                throw new SQLException("No se generó el identificador del usuario.");
            }
        }
    }

    private int insertarPerfilPersonal(Connection conexion, Personal personal,
            String numeroEmpleado, String puesto, int idUsuario) throws SQLException {
        String consulta = "INSERT INTO personal (noPersonal, puesto, especialidad, cupoTutorados, "
                + "disponible, fechaContratacion, idUsuario) "
                + "VALUES (?, ?, ?, ?, ?, CURDATE(), ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(
                consulta, Statement.RETURN_GENERATED_KEYS)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, numeroEmpleado);
            sentencia.setString(indiceParametro++, puesto);
            sentencia.setString(indiceParametro++, personal.getEspecialidad());
            sentencia.setInt(indiceParametro++, personal.getCupoTutorados());
            sentencia.setBoolean(indiceParametro++, true);
            sentencia.setInt(indiceParametro++, idUsuario);
            sentencia.executeUpdate();

            try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                if (llavesGeneradas.next()) {
                    return llavesGeneradas.getInt(1);
                }
                throw new SQLException("No se generó el identificador del personal.");
            }
        }
    }

    private Personal mapearPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdPersonal(resultado.getInt("idPersonal"));
        personal.setNoPersonal(resultado.getString("noPersonal"));
        personal.setPuesto(resultado.getString("puesto"));
        personal.setEspecialidad(resultado.getString("especialidad"));
        personal.setCupoTutorados(resultado.getInt("cupoTutorados"));
        personal.setEsDisponible(resultado.getBoolean("disponible"));
        personal.setFechaContratacion(resultado.getString("fechaContratacion"));
        personal.setIdUsuario(resultado.getInt("idUsuario"));
        personal.setNombre(resultado.getString("nombre"));
        personal.setApellidoPaterno(resultado.getString("apellidoPaterno"));
        personal.setApellidoMaterno(resultado.getString("apellidoMaterno"));
        personal.setCorreo(resultado.getString("correo"));
        personal.setIdRol(resultado.getInt("idRol"));
        personal.setRol(resultado.getString("rol"));
        personal.setIdEstatus(resultado.getInt("idEstatus"));
        personal.setEstatus(resultado.getString("estatus"));
        return personal;
    }

    private void registrarBitacora(Connection conexion, String accion,
            int idRegistro, String detalle, int idUsuarioEjecutor) throws SQLException {
        String consulta = "INSERT INTO bitacora (accion, tablaAfectada, idRegistroAfectado, "
                + "detalle, idUsuario) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, accion);
            sentencia.setString(indiceParametro++, TABLA_PERSONAL);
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
