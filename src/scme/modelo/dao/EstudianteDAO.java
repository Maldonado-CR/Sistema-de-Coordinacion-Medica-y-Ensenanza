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
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IEstudianteRepositorio;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.ConexionBaseDatos;

/**
 *
 * @author Maria Jose
 */
public class EstudianteDAO implements IEstudianteRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(EstudianteDAO.class.getName());
    private static final int ID_ROL_ESTUDIANTE = 1;
    private static final int ID_ESTATUS_ACTIVO = 1;

    @Override
    public OperacionResultado registrarEstudiante(Estudiante estudiante) {
        
        OperacionResultado resultado = new OperacionResultado(true, "Error de conexión a la base de datos, "
                + "intente más tarde.");
        
        String consultaUsuario = "INSERT INTO usuarios (nombre, apellidoPaterno, "
                + "apellidoMaterno, correo, password, idRol, idEstatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        String consultaEstudiante = "INSERT INTO estudiantes (matricula, institucionProcedencia, "
                + "fechaIngreso, idUsuario, idTipoEstudiante) VALUES (?, ?, CURDATE(), ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentenciaUsuario = conexion.prepareStatement(
                consultaUsuario, Statement.RETURN_GENERATED_KEYS)) {

            sentenciaUsuario.setString(1, estudiante.getNombre());
            sentenciaUsuario.setString(2, estudiante.getApellidoPaterno());
            sentenciaUsuario.setString(3, estudiante.getApellidoMaterno());
            sentenciaUsuario.setString(4, estudiante.getCorreo());
            sentenciaUsuario.setString(5, estudiante.getMatricula());
            sentenciaUsuario.setInt(6, ID_ROL_ESTUDIANTE);
            sentenciaUsuario.setInt(7, ID_ESTATUS_ACTIVO);

            int filasUsuario = sentenciaUsuario.executeUpdate();
            if (filasUsuario > 0) {
                try (ResultSet llaves = sentenciaUsuario.getGeneratedKeys()) {
                    
                    if (llaves.next()) {
                        
                        int idUsuarioGenerado = llaves.getInt(1);
                        
                        try (PreparedStatement sentenciaEstudiante =conexion.prepareStatement(consultaEstudiante)) {
                            sentenciaEstudiante.setString(1,estudiante.getMatricula());
                            sentenciaEstudiante.setString(2,estudiante.getInstitucionProcedencia());
                            sentenciaEstudiante.setInt(3, idUsuarioGenerado);
                            sentenciaEstudiante.setInt(4,estudiante.getIdTipoEstudiante());

                            int filasEstudiante = sentenciaEstudiante.executeUpdate();
                            
                            if (filasEstudiante > 0) {
                                resultado.setError(false);
                                resultado.setMensaje("Estudiante registrado exitosamente.");
                            }
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al registrar estudiante en la base de datos.",ex);
        }
        return resultado;
    }

    @Override
    public OperacionResultado modificarEstudiante(Estudiante estudiante) {
        
        OperacionResultado resultado = new OperacionResultado(true,"Error de conexión a la base de datos, intente más tarde.");
        String consultaUsuario = "UPDATE usuarios SET nombre = ?, apellidoPaterno = ?, "
                + "apellidoMaterno = ?, correo = ? WHERE idUsuario = ?";
        
        String consultaEstudiante = "UPDATE estudiantes SET institucionProcedencia = ?, "
                + "idTipoEstudiante = ? WHERE idEstudiante = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentenciaUsuario = conexion.prepareStatement(consultaUsuario);
             PreparedStatement sentenciaEstudiante = conexion.prepareStatement(consultaEstudiante)) {

            sentenciaUsuario.setString(1, estudiante.getNombre());
            sentenciaUsuario.setString(2, estudiante.getApellidoPaterno());
            sentenciaUsuario.setString(3, estudiante.getApellidoMaterno());
            sentenciaUsuario.setString(4, estudiante.getCorreo());
            sentenciaUsuario.setInt(5, estudiante.getIdUsuario());

            sentenciaEstudiante.setString(1,estudiante.getInstitucionProcedencia());
            sentenciaEstudiante.setInt(2, estudiante.getIdTipoEstudiante());
            sentenciaEstudiante.setInt(3, estudiante.getIdEstudiante());

            int filasUsuario = sentenciaUsuario.executeUpdate();
            int filasEstudiante = sentenciaEstudiante.executeUpdate();

            if (filasUsuario > 0 && filasEstudiante > 0) {
                resultado.setError(false);
                resultado.setMensaje("Datos del estudiante actualizados correctamente.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,"Error al modificar estudiante en la base de datos.",ex);
        }
        return resultado;
    }

    @Override
    public Estudiante obtenerEstudiantePorMatricula(String matricula) {
        Estudiante estudiante = null;
        String consulta = "SELECT e.idEstudiante, e.idUsuario, e.matricula, u.nombre, "
                + "u.apellidoPaterno, u.apellidoMaterno, e.institucionProcedencia, e.idTipoEstudiante, "
                + "t.tipo AS tipoEstudiante, u.correo FROM estudiantes e INNER JOIN usuarios u "
                + "ON e.idUsuario = u.idUsuario INNER JOIN tiposEstudiante t ON e.idTipoEstudiante = t.idTipoEstudiante "
                + "WHERE e.matricula = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) { 
            sentencia.setString(1, matricula);
            
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    estudiante = mapearEstudiante(resultados);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al consultar estudiante por matrícula.", excepcion);
        }
        return estudiante;
    }

    private Estudiante mapearEstudiante(ResultSet resultados)
            throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante(resultados.getInt("idEstudiante"));
        estudiante.setIdUsuario(resultados.getInt("idUsuario"));
        estudiante.setMatricula(resultados.getString("matricula"));
        estudiante.setNombre(resultados.getString("nombre"));
        estudiante.setApellidoPaterno(resultados.getString("apellidoPaterno"));
        estudiante.setApellidoMaterno(resultados.getString("apellidoMaterno"));
        estudiante.setInstitucionProcedencia(resultados.getString("institucionProcedencia"));
        estudiante.setIdTipoEstudiante(resultados.getInt("idTipoEstudiante"));
        estudiante.setTipoEstudiante(resultados.getString("tipoEstudiante"));
        estudiante.setCorreo(resultados.getString("correo"));
        return estudiante;
    }
}

