/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IAutenticacionRepositorio;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.UsuarioEstatus;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *S
 * @author cinth
 */
public class AutenticacionDAO implements IAutenticacionRepositorio{
    
    private static final Logger LOGGER = Logger.getLogger(AutenticacionDAO.class.getName());

    private static final int ID_USUARIO_NO_ENCONTRADO = -1;
    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final String CADENA_VACIA = "";

    @Override
    public int verificarCredenciales(String identificador, String password)
            throws BaseDatosException {
        int idUsuario = ID_USUARIO_NO_ENCONTRADO;
        String consulta = "SELECT u.idUsuario "
                + "FROM usuarios u "
                + "LEFT JOIN estudiantes e ON u.idUsuario = e.idUsuario "
                + "LEFT JOIN personal p ON u.idUsuario = p.idUsuario "
                + "WHERE (u.correo = ? OR e.matricula = ? OR p.noPersonal = ?) "
                + "AND u.password = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, identificador);
            sentencia.setString(indiceParametro++, identificador);
            sentencia.setString(indiceParametro++, identificador);
            sentencia.setString(indiceParametro++, password);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    idUsuario = resultado.getInt("idUsuario");
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al verificar las credenciales del usuario.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return idUsuario;
    }

    @Override
    public EstatusUsuarioEnum verificarEstatusUsuario(int idUsuario) throws BaseDatosException {
        EstatusUsuarioEnum estatus = null;
        String consulta = "SELECT u.idEstatus "
                + "FROM usuarios u "
                + "INNER JOIN estatusUsuario e ON e.idEstatus = u.idEstatus "
                + "WHERE u.idUsuario = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    int idEstatus = resultado.getInt("idEstatus");
                    estatus = EstatusUsuarioEnum.obtenerPorId(idEstatus);
                    if (estatus == null) {
                        LOGGER.log(Level.WARNING,
                                "El idEstatus {0} no corresponde a un estatus válido.", idEstatus);
                        throw new BaseDatosException(
                                ConstantesMensajesSistema.ERROR_INTEGRIDAD_DATOS);
                    }
                } else {
                    LOGGER.log(Level.WARNING,
                            "No se encontró el estatus para el usuario con ID: {0}", idUsuario);
                    throw new BaseDatosException(
                            ConstantesMensajesSistema.ERROR_INTEGRIDAD_DATOS);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al consultar el estatus del usuario.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return estatus;
    }

    @Override
    public Usuario obtenerInformacionUsuario(int idUsuario) throws BaseDatosException {
        Usuario usuario = new Usuario();
        String consulta = "SELECT u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, "
                + "u.correo, u.idRol, r.rol, u.idEstatus, e.estatus "
                + "FROM usuarios u "
                + "INNER JOIN roles r ON r.idRol = u.idRol "
                + "INNER JOIN estatusUsuario e ON u.idEstatus = e.idEstatus "
                + "WHERE u.idUsuario = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    usuario.setIdUsuario(resultado.getInt("idUsuario"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                    String apellidoMaterno = resultado.getString("apellidoMaterno");
                    usuario.setApellidoMaterno(
                            (apellidoMaterno != null) ? apellidoMaterno : CADENA_VACIA);
                    usuario.setCorreo(resultado.getString("correo"));
                    usuario.setIdRol(resultado.getInt("idRol"));
                    usuario.setRol(resultado.getString("rol"));
                    usuario.setIdEstatus(resultado.getInt("idEstatus"));
                    usuario.setEstatus(resultado.getString("estatus"));
                } else {
                    LOGGER.log(Level.WARNING,
                            "No se encontró información completa para el usuario con ID: {0}",
                            idUsuario);
                    throw new BaseDatosException(
                            ConstantesMensajesSistema.ERROR_INTEGRIDAD_DATOS);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al obtener la información del usuario.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return usuario;
    } 
}
