/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IEstudianteRepositorio;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class EstudianteDAO implements IEstudianteRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(EstudianteDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final int ID_LLAVE_GENERADA = 1;
    private static final String COLUMNA_TOTAL = "total";
    private static final String LOG_ERROR_REGISTRO = "Error al registrar el estudiante "
            + "en la base de datos.";
    private static final String LOG_ERROR_MATRICULA = "Error al verificar existencia "
            + "de matrícula,";
    private static final String LOG_ERROR_CORREO = "Error al verificar existencia del correo.";
    private static final String LOG_ERROR_ROLLBACK = "Error al revertir la transacción "
            + "del estudiante.";
    

    @Override
    public OperacionResultado registrarEstudiante(Usuario usuario, Estudiante estudiante, String password)
    throws BaseDatosException {
        
        OperacionResultado resultado = new OperacionResultado(true, ConstantesMensajesSistema.ERROR_REGISTRO_ESTUDIANTE);
        
        String consultaUsuario = "INSERT INTO usuarios (nombre, apellidoPaterno, "
                + "apellidoMaterno, correo, password, idRol, idEstatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        String consultaEstudiante = "INSERT INTO estudiantes (matricula, institucionProcedencia, "
                + "fechaIngreso, fechaEgreso, idUsuario, idTipoEstudiante) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos()) {
            conexion.setAutoCommit(false);
            
            try (PreparedStatement sentenciaUsuario = conexion.prepareStatement(
                consultaUsuario, Statement.RETURN_GENERATED_KEYS)) {

            sentenciaUsuario.setString(1, usuario.getNombre());
            sentenciaUsuario.setString(2, usuario.getApellidoPaterno());
            sentenciaUsuario.setString(3, usuario.getApellidoMaterno());
            sentenciaUsuario.setString(4, usuario.getCorreo());
            sentenciaUsuario.setString(5, password);
            sentenciaUsuario.setInt(6, Rol.ESTUDIANTE.getIdRol());
            sentenciaUsuario.setInt(7, EstatusUsuarioEnum.ACTIVO.getIdEstatus());

            int filasUsuario = sentenciaUsuario.executeUpdate();
            if (filasUsuario > SIN_FILAS) {
                try (ResultSet llaves = sentenciaUsuario.getGeneratedKeys()) {
           
                    if (llaves.next()) {
                        
                        int idUsuarioGenerado = llaves.getInt(ID_LLAVE_GENERADA);
                        
                        try (PreparedStatement sentenciaEstudiante =conexion.prepareStatement(consultaEstudiante)) {
                            sentenciaEstudiante.setString(1,estudiante.getMatricula());
                            sentenciaEstudiante.setString(2,estudiante.getInstitucionProcedencia());
                            sentenciaEstudiante.setDate(3, new Date(estudiante.getFechaIngreso().getTime()));
                            
                            if (estudiante.getFechaEgreso() != null) {
                                sentenciaEstudiante.setDate(4, new Date(estudiante.getFechaEgreso().getTime()));
                            } else {
                                sentenciaEstudiante.setNull(4, Types.DATE);
                            }
                            sentenciaEstudiante.setInt(5, idUsuarioGenerado);
                            sentenciaEstudiante.setInt(6,estudiante.getIdTipoEstudiante());

                            int filasEstudiante = sentenciaEstudiante.executeUpdate();
                            
                            if (filasEstudiante > SIN_FILAS) {
                                conexion.commit();
                                resultado.setError(false);
                                resultado.setMensaje(ConstantesMensajesSistema.ESTUDIANTE_REGISTRADO);
                            } else {
                                conexion.rollback();
                            }
                        }
                    }
                }
            } else {
                conexion.rollback();
            }
        } catch (SQLException ex) {
            try {
                conexion.rollback();
            } catch (SQLException exRollback) {
                LOGGER.log(Level.SEVERE, LOG_ERROR_ROLLBACK, exRollback);
            }
            LOGGER.log(Level.SEVERE, LOG_ERROR_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }

    @Override
    public boolean existeMatricula(String matricula) throws BaseDatosException {
        boolean existeMatricula = false;
        
        String consultaMatricula = "SELECT COUNT(*) AS total FROM estudiantes "
                + "WHERE matricula = ?";
        
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
                PreparedStatement sentencia = conexion.prepareStatement(consultaMatricula)) {
            
            sentencia.setString(1, matricula);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    existeMatricula = resultados.getInt(COLUMNA_TOTAL) > SIN_FILAS;
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_MATRICULA, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        
        return existeMatricula;
    }

    @Override
    public boolean existeCorreo(String correo) throws BaseDatosException {
        boolean existeCorreo = false;
        
        String consultaCorreo = "SELECT COUNT(*) AS total FROM usuarios WHERE correo = ?";
        
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
                PreparedStatement sentencia = conexion.prepareStatement(consultaCorreo)) {
            
            sentencia.setString(1, correo);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    existeCorreo = resultados.getInt(COLUMNA_TOTAL) > SIN_FILAS;
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, LOG_ERROR_CORREO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        
        return existeCorreo;
    }
}

