/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IConstanciaRepositorio;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.ConexionBaseDatos;

/**
 *
 * @author Maria Jose
 */
public class ConstanciaDAO implements IConstanciaRepositorio {
    private static final Logger LOGGER = Logger.getLogger(ConstanciaDAO.class.getName());
    private static final String ESTATUS_PENDIENTE = "Pendiente";

    @Override
    public OperacionResultado registrarConstancia(Constancia constancia) {
        
        OperacionResultado resultado = new OperacionResultado(true, "Error al guardar la constancia, intente más tarde.");
        
        String consulta = "INSERT INTO constancias (nombreArchivo, rutaArchivo, fechaCarga, "
                + "estatusValidacion, idInscripcion) VALUES (?, ?, NOW(), ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, constancia.getNombreArchivo());
            sentencia.setString(2, constancia.getRutaArchivo());
            sentencia.setString(3, ESTATUS_PENDIENTE);
            sentencia.setInt(4, constancia.getIdInscripcion());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                resultado.setError(false);
                resultado.setMensaje("Constancia enviada exitosamente.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al registrar la constancia en la base de datos.",ex);
        }
        return resultado;
    }

    @Override
    public OperacionResultado validarConstancia(Constancia constancia) {
        OperacionResultado resultado = new OperacionResultado(true, "Error de conexión a "
                + "la base de datos, intente más tarde.");
        
        String consulta = "UPDATE constancias SET estatusValidacion = ?, comentarios = ?, "
                + "fechaRevision = NOW(), idUsuarioRevisor = ? WHERE idConstancia = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, constancia.getEstatusValidacion());
            sentencia.setString(2, constancia.getComentarios());
            sentencia.setInt(3, constancia.getIdUsuarioRevisor());
            sentencia.setInt(4, constancia.getIdConstancia());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                resultado.setError(false);
                resultado.setMensaje("Dictamen de constancia registrado correctamente.");
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,"Error al validar la constancia en la base de datos.",ex);
        }
        return resultado;
    }

    @Override
    public List<Constancia> obtenerConstanciasPendientes() {
        List<Constancia> constancias = new ArrayList<>();
        String consulta = "SELECT idConstancia, nombreArchivo, rutaArchivo, "
                + "fechaCarga, estatusValidacion, comentarios, fechaRevision, "
                + "idInscripcion, idUsuarioRevisor "
                + "FROM constancias WHERE estatusValidacion = ?";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, ESTATUS_PENDIENTE);
            
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {constancias.add(mapearConstancia(resultados));
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,
                    "Error al consultar las constancias pendientes.",ex);
        }
        return constancias;
    }

    private Constancia mapearConstancia(ResultSet resultados)
            throws SQLException {
        Constancia constancia = new Constancia();
        constancia.setIdConstancia(resultados.getInt("idConstancia"));
        constancia.setNombreArchivo(resultados.getString("nombreArchivo"));
        constancia.setRutaArchivo(resultados.getString("rutaArchivo"));
        constancia.setFechaCarga(resultados.getTimestamp("fechaCarga"));
        constancia.setEstatusValidacion(
                resultados.getString("estatusValidacion"));
        constancia.setComentarios(resultados.getString("comentarios"));
        constancia.setFechaRevision(resultados.getTimestamp("fechaRevision"));
        constancia.setIdInscripcion(resultados.getInt("idInscripcion"));
        int idRevisor = resultados.getInt("idUsuarioRevisor");
        if (!resultados.wasNull()) {
            constancia.setIdUsuarioRevisor(idRevisor);
        }
        return constancia;
    }
}
