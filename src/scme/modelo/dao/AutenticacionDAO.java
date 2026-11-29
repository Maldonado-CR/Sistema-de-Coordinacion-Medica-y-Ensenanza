/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import scme.dominio.contrato.IAutenticacionRepositorio;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.UsuarioEstatus;
import scme.modelo.ConexionBaseDatos;

/**
 *S
 * @author cinth
 */
public class AutenticacionDAO implements IAutenticacionRepositorio{
    @Override
    public int verificarCredenciales(String identificador, String password) throws RuntimeException {
        int idUsuario = -1;
        String consulta = "SELECT u.idUsuario "
                + "FROM usuarios u "
                + "LEFT JOIN estudiantes e ON u.idUsuario = e.idUsuario "
                + "LEFT JOIN personal p ON u.idUsuario = p.idUsuario "
                + "WHERE (u.correo = ? OR e.matricula = ? OR p.noPersonal = ?) "
                + "AND u.password = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement ps = conexion.prepareStatement(consulta)) {
            ps.setString(1, identificador);
            ps.setString(2, identificador);
            ps.setString(3, identificador);
            ps.setString(4, password);

            try (ResultSet resultado = ps.executeQuery()) {
                if (resultado.next()) {
                    idUsuario = resultado.getInt("idUsuario");
                }
            }
            return idUsuario;
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión con la base de datos.");
        }
    }

    @Override
    public UsuarioEstatus verificarEstatusUsuario(int idUsuario) throws RuntimeException {
        UsuarioEstatus estatus = new UsuarioEstatus();
        String consulta = "SELECT u.idEstatus, e.estatus "
                + "FROM usuarios u "
                + "INNER JOIN estatusUsuario e ON e.idEstatus = u.idEstatus "
                + "WHERE u.idUsuario = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement ps = conexion.prepareStatement(consulta)) {
            ps.setInt(1, idUsuario);
            try (ResultSet resultado = ps.executeQuery()) {
                if (resultado.next()) {
                    estatus.setIdEstatus(resultado.getInt("idEstatus"));
                    estatus.setEstatus(resultado.getString("estatus"));
                    return estatus;
                } else {
                    throw new RuntimeException("Error en la integridad de los datos, inténtelo más tarde.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión con la base de datos.");
        }
    }

    @Override
    public Usuario obtenerInformacionUsuario(int idUsuario) throws RuntimeException {
        Usuario usuario = new Usuario();
        String consulta = "SELECT u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, "
                + "u.correo, u.idRol, r.rol, u.idEstatus, e.estatus "
                + "FROM usuarios u "
                + "INNER JOIN roles r ON r.idRol = u.idRol "
                + "INNER JOIN estatusUsuario e ON u.idEstatus = e.idEstatus "
                + "WHERE u.idUsuario = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement ps = conexion.prepareStatement(consulta)) {
            ps.setInt(1, idUsuario);
            try (ResultSet resultado = ps.executeQuery()) {
                if (resultado.next()) {
                    usuario.setIdUsuario(resultado.getInt("idUsuario"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                    usuario.setApellidoMaterno(
                            resultado.getString("apellidoMaterno") != null ? resultado.getString("apellidoMaterno") : "");
                    usuario.setCorreo(resultado.getString("correo"));
                    usuario.setIdRol(resultado.getInt("idRol"));
                    usuario.setRol(resultado.getString("rol"));
                    usuario.setIdEstatus(resultado.getInt("idEstatus"));
                    usuario.setEstatus(resultado.getString("estatus"));
                    return usuario;
                } else {
                    throw new RuntimeException("Error en la integridad de los datos, inténtelo más tarde.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión con la base de datos.");
        }
    }
    
}
