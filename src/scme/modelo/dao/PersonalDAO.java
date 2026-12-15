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
import scme.dominio.contrato.IPersonalRepositorio;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.enumeraciones.EstatusAsignacion;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class PersonalDAO implements IPersonalRepositorio{
    private static final Logger LOGGER = Logger.getLogger(PersonalDAO.class.getName());

    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final int COLUMNA_LLAVE_GENERADA = 1;
    private static final int ID_INVALIDO = 0;
    private static final int CONTEO_VACIO = 0;
    private static final int SIN_EXCLUSION = 0;
    private static final int SIN_CUPO_TUTORADOS = 0;
    private static final int MAX_CUPO_TUTORADOS = 20;
    private static final String PREFIJO_EMPLEADO = "EMP-";
    private static final String PUESTO_POR_DEFECTO = "Personal de Enseñanza";
    private static final String TABLA_PERSONAL = "personal";
    private static final String ACCION_REGISTRO = "Registrar Personal (CU2)";
    private static final String ACCION_MODIFICACION = "Modificar Personal (CU3)";
    private static final String ERROR_CONSULTA = "Error al consultar tutores disponibles.";

    @Override
    public List<Rol> obtenerRolesPersonal() throws BaseDatosException {
        List<Rol> roles = new ArrayList<Rol>();
        String consulta = "SELECT idRol, rol FROM roles WHERE idRol <> ? ORDER BY rol ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, Rol.ESTUDIANTE.getIdRol());
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Rol rol = Rol.obtenerPorId(resultado.getInt("idRol"));
                    if (rol != null) {
                        roles.add(rol);
                    }
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al consultar el catálogo de roles de personal.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO, excepcion);
        }
        return roles;
    }

    @Override
    public List<EstatusUsuarioEnum> obtenerEstatusUsuario() throws BaseDatosException {
        List<EstatusUsuarioEnum> estatusUsuarios = new ArrayList<EstatusUsuarioEnum>();
        String consulta = "SELECT idEstatus FROM estatusUsuario ORDER BY idEstatus ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                EstatusUsuarioEnum estatus = EstatusUsuarioEnum.obtenerPorId(
                        resultado.getInt("idEstatus"));
                if (estatus != null) {
                    estatusUsuarios.add(estatus);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al consultar el catálogo de estatus de usuario.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_CATALOGOS, excepcion);
        }
        return estatusUsuarios;
    }

    @Override
    public boolean existeCorreo(String correo, int idUsuarioExcluir) throws BaseDatosException {
        boolean correoDuplicado = false;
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
                    correoDuplicado = resultado.getInt("total") > CONTEO_VACIO;
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al validar duplicidad de correo electrónico.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return correoDuplicado;
    }

    @Override
    public boolean registrarPersonal(Personal personal, int idUsuarioEjecutor)
            throws BaseDatosException {
        boolean registroExitoso = false;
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
            registroExitoso = true;
            LOGGER.log(Level.INFO, "Personal registrado exitosamente con ID: {0}", idPersonalGenerado);
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al registrar nuevo personal en base de datos.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
        return registroExitoso;
    }

    @Override
    public Personal buscarPersonalPorCriterio(String criterio) throws BaseDatosException {
        Personal personal = null;
        String patronBusqueda = "%" + criterio.trim() + "%";
        String consulta = "SELECT p.idPersonal, p.noPersonal, p.puesto, p.idArea, "
                + "a.nombreArea, p.cupoTutorados, p.disponible, p.fechaContratacion, "
                + "u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, "
                + "u.correo, u.idRol, r.rol, u.idEstatus, e.estatus "
                + "FROM personal p "
                + "INNER JOIN usuarios u ON p.idUsuario = u.idUsuario "
                + "INNER JOIN roles r ON u.idRol = r.idRol "
                + "INNER JOIN estatusUsuario e ON u.idEstatus = e.idEstatus "
                + "LEFT JOIN areas a ON p.idArea = a.idArea "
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
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return personal;
    }

    @Override
    public boolean modificarPersonal(Personal personal, int idUsuarioEjecutor)
            throws BaseDatosException {
        boolean modificacionExitosa = false;
        Connection conexion = null;
        String consultaUsuario = "UPDATE usuarios SET nombre = ?, apellidoPaterno = ?, "
                + "apellidoMaterno = ?, correo = ?, idRol = ?, idEstatus = ? "
                + "WHERE idUsuario = ?";
        String consultaPersonal = "UPDATE personal SET idArea = ?, cupoTutorados = ? "
                + "WHERE idPersonal = ?";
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

            int cupoAplicado = resolverCupoTutorados(personal);
            try (PreparedStatement sentenciaPersonal = conexion.prepareStatement(consultaPersonal)) {
                int indiceParametro = VALOR_INICIAL_PARAMETRO;
                Integer idArea = personal.getIdArea();
                if (idArea != null && idArea > ID_INVALIDO) {
                    sentenciaPersonal.setInt(indiceParametro++, idArea);
                } else {
                    sentenciaPersonal.setNull(indiceParametro++, Types.INTEGER);
                }
                sentenciaPersonal.setInt(indiceParametro++, cupoAplicado);
                sentenciaPersonal.setInt(indiceParametro++, personal.getIdPersonal());
                sentenciaPersonal.executeUpdate();
            }

            registrarBitacora(conexion, ACCION_MODIFICACION, personal.getIdPersonal(),
                    "Actualización de datos para: " + personal.getCorreo(), idUsuarioEjecutor);

            conexion.commit();
            modificacionExitosa = true;
            LOGGER.log(Level.INFO, "Datos del personal actualizados para ID: {0}", personal.getIdPersonal());
        } catch (SQLException excepcion) {
            revertirTransaccion(conexion);
            LOGGER.log(Level.SEVERE, "Error al modificar datos del personal.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        } finally {
            cerrarConexionSilenciosamente(conexion);
        }
        return modificacionExitosa;
    }

    private int resolverCupoTutorados(Personal personal) {
        int cupoAplicado = SIN_CUPO_TUTORADOS;
        if (personal.getIdRol() == Rol.TUTOR.getIdRol()) {
            int cupoSolicitado = personal.getCupoTutorados();
            if (cupoSolicitado > SIN_CUPO_TUTORADOS && cupoSolicitado <= MAX_CUPO_TUTORADOS) {
                cupoAplicado = cupoSolicitado;
            } else {
                cupoAplicado = MAX_CUPO_TUTORADOS;
            }
        }
        return cupoAplicado;
    }

    private int insertarUsuario(Connection conexion, Personal personal) throws SQLException {
        int idUsuarioGenerado = ID_INVALIDO;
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
            sentencia.setInt(indiceParametro++, EstatusUsuarioEnum.ACTIVO.getIdEstatus());
            sentencia.executeUpdate();

            try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                if (llavesGeneradas.next()) {
                    idUsuarioGenerado = llavesGeneradas.getInt(COLUMNA_LLAVE_GENERADA);
                } else {
                    throw new SQLException("No se generó el identificador del usuario.");
                }
            }
        }
        return idUsuarioGenerado;
    }

    private int insertarPerfilPersonal(Connection conexion, Personal personal,
            String numeroEmpleado, String puesto, int idUsuario) throws SQLException {
        int idPersonalGenerado = ID_INVALIDO;
        String consulta = "INSERT INTO personal (noPersonal, puesto, idArea, cupoTutorados, "
                + "disponible, fechaContratacion, idUsuario) "
                + "VALUES (?, ?, ?, ?, ?, CURDATE(), ?)";
        int cupoAplicado = resolverCupoTutorados(personal);
        try (PreparedStatement sentencia = conexion.prepareStatement(
                consulta, Statement.RETURN_GENERATED_KEYS)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, numeroEmpleado);
            sentencia.setString(indiceParametro++, puesto);
            Integer idArea = personal.getIdArea();
            if (idArea != null && idArea > ID_INVALIDO) {
                sentencia.setInt(indiceParametro++, idArea);
            } else {
                sentencia.setNull(indiceParametro++, Types.INTEGER);
            }
            sentencia.setInt(indiceParametro++, cupoAplicado);
            sentencia.setBoolean(indiceParametro++, true);
            sentencia.setInt(indiceParametro++, idUsuario);
            sentencia.executeUpdate();

            try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                if (llavesGeneradas.next()) {
                    idPersonalGenerado = llavesGeneradas.getInt(COLUMNA_LLAVE_GENERADA);
                } else {
                    throw new SQLException("No se generó el identificador del personal.");
                }
            }
        }
        return idPersonalGenerado;
    }
    
    @Override
    public List<Personal> obtenerTodoElPersonal() throws BaseDatosException {
        List<Personal> listaPersonal = new ArrayList<Personal>();
        String consulta = "SELECT p.idPersonal, p.noPersonal, p.puesto, p.idArea, "
                + "a.nombreArea, p.cupoTutorados, p.disponible, p.fechaContratacion, "
                + "u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, "
                + "u.correo, u.idRol, r.rol, u.idEstatus, e.estatus "
                + "FROM personal p "
                + "INNER JOIN usuarios u ON p.idUsuario = u.idUsuario "
                + "INNER JOIN roles r ON u.idRol = r.idRol "
                + "INNER JOIN estatusUsuario e ON u.idEstatus = e.idEstatus "
                + "LEFT JOIN areas a ON p.idArea = a.idArea "
                + "ORDER BY u.nombre ASC, u.apellidoPaterno ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                listaPersonal.add(mapearPersonal(resultado));
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al obtener la lista del personal registrado.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO, excepcion);
        }
        return listaPersonal;
    }

    private Personal mapearPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdPersonal(resultado.getInt("idPersonal"));
        personal.setNoPersonal(resultado.getString("noPersonal"));
        personal.setPuesto(resultado.getString("puesto"));
        int idArea = resultado.getInt("idArea");
        personal.setIdArea(resultado.wasNull() ? null : Integer.valueOf(idArea));
        personal.setNombreArea(resultado.getString("nombreArea"));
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

    @Override
    public List<Personal> obtenerTutoresDisponibles() throws BaseDatosException {
        
        List<Personal> tutoresDisponibles = new ArrayList<>();
        
        String consultaTutores = "SELECT p.idPersonal, p.noPersonal, p.puesto, p.idArea, "
                + "a.nombreArea, p.cupoTutorados, p.disponible, p.fechaContratacion, u.idUsuario, "
                + "u.nombre, u.apellidoPaterno, u.apellidoMaterno, u.correo, u.idRol, r.rol, "
                + "u.idEstatus, e.estatus FROM personal p "
                + "INNER JOIN usuarios u ON p.idUsuario = u.idUsuario "
                + "INNER JOIN roles r ON u.idRol = r.idRol "
                + "INNER JOIN estatusUsuario e ON u.idEstatus = e.idEstatus "
                + "LEFT JOIN areas a ON p.idArea = a.idArea WHERE u.idRol = ? AND u.idEstatus = ? "
                + "AND p.disponible = ? AND (SELECT COUNT(*) FROM asignacionesTutores at "
                + "WHERE at.idPersonalTutor = p.idPersonal AND at.estatus = ?) < ? "
                + "ORDER BY u.apellidoPaterno ASC, u.nombre ASC";
        
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos(); 
                PreparedStatement sentencia = conexion.prepareStatement(consultaTutores)) {
            
            int indice = VALOR_INICIAL_PARAMETRO;
            
            sentencia.setInt(indice ++, Rol.TUTOR.getIdRol());
            sentencia.setInt(indice ++ , EstatusUsuarioEnum.ACTIVO.getIdEstatus());
            sentencia.setBoolean(indice ++, true);
            sentencia.setString(indice ++, EstatusAsignacion.VIGENTE.getDescripcion());
            sentencia.setInt(indice ++, MAX_CUPO_TUTORADOS);
            
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    tutoresDisponibles.add(mapearPersonal(resultado));
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, ERROR_CONSULTA, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        
        return tutoresDisponibles;
    }
}
