/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import scme.dominio.contrato.IRecuperacionRepositorio;
import scme.dominio.pojo.Usuario;
import scme.modelo.ConexionBaseDatos;

/**
 *
 * @author cinth
 */
public class RecuperacionDAO implements IRecuperacionRepositorio {

    @Override
    public Usuario obtenerUsuarioPorCorreo(String correo) throws RuntimeException {
        Usuario usuario = null;
        String consulta = "SELECT idUsuario, nombre, correo, idEstatus "
                + "FROM usuarios WHERE correo = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement ps = conexion.prepareStatement(consulta)) {
            ps.setString(1, correo);
            try (ResultSet resultado = ps.executeQuery()) {
                if (resultado.next()) {
                    usuario = new Usuario();
                    usuario.setIdUsuario(resultado.getInt("idUsuario"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setCorreo(resultado.getString("correo"));
                    usuario.setIdEstatus(resultado.getInt("idEstatus"));
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión con la base de datos.");
        }
    }

    @Override
    public boolean actualizarPassword(int idUsuario, String nuevaPasswordCifrada) throws RuntimeException {
        String consulta = "UPDATE usuarios "
                + "SET password = ?, ultimoCambioPassword = NOW(), intentosFallidos = 0, idEstatus = 1 "
                + "WHERE idUsuario = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement ps = conexion.prepareStatement(consulta)) {
            ps.setString(1, nuevaPasswordCifrada);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la contraseña en la base de datos.");
        }
    }
}