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
import scme.dominio.contrato.IRecuperacionRepositorio;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class RecuperacionContraseniaDAO implements IRecuperacionRepositorio {

    private static final Logger LOGGER = Logger.getLogger(RecuperacionContraseniaDAO.class.getName());

    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final int SIN_INTENTOS_FALLIDOS = 0;
    private static final int SIN_FILAS_AFECTADAS = 0;

    @Override
    public Usuario obtenerUsuarioPorCorreo(String correo) throws BaseDatosException {
        Usuario usuario = null;
        String consulta = "SELECT idUsuario, nombre, correo, idEstatus "
                + "FROM usuarios WHERE correo = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, correo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    usuario = new Usuario();
                    usuario.setIdUsuario(resultado.getInt("idUsuario"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setCorreo(resultado.getString("correo"));
                    usuario.setIdEstatus(resultado.getInt("idEstatus"));
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al consultar el usuario por correo electrónico.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return usuario;
    }

    @Override
    public boolean actualizarPassword(int idUsuario, String nuevaPasswordCifrada)
            throws BaseDatosException {
        boolean actualizacionExitosa = false;
        String consulta = "UPDATE usuarios "
                + "SET password = ?, ultimoCambioPassword = NOW(), intentosFallidos = ?, idEstatus = ? "
                + "WHERE idUsuario = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setString(indiceParametro++, nuevaPasswordCifrada);
            sentencia.setInt(indiceParametro++, SIN_INTENTOS_FALLIDOS);
            sentencia.setInt(indiceParametro++, EstatusUsuarioEnum.ACTIVO.getIdEstatus());
            sentencia.setInt(indiceParametro++, idUsuario);
            actualizacionExitosa = sentencia.executeUpdate() > SIN_FILAS_AFECTADAS;
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al actualizar la contraseña del usuario.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_ACTUALIZAR_CONTRASENA, excepcion);
        }
        return actualizacionExitosa;
    }
}