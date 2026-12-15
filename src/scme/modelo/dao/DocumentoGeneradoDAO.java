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
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import scme.dominio.contrato.IDocumentoGeneradoRepositorio;
import scme.dominio.pojo.DocumentoGenerado;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.TipoReporte;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class DocumentoGeneradoDAO implements IDocumentoGeneradoRepositorio {
    
    private static final Logger LOGGER = Logger.getLogger(DocumentoGeneradoDAO.class.getName());
    private static final int SIN_FILAS = 0;
    private static final int COLUMNAS_REPORTE = 4;
    private static final String LOG_ERROR_REGISTRO = "Error al registrar el documento generado "
            + "en la base de datos.";
    private static final String LOG_ERROR_REPORTE = "Error al consultar los datos "
            + "del reporte.";

    @Override
    public OperacionResultado registrarDocumentoGenerado(DocumentoGenerado documento) 
    throws BaseDatosException {
        
        OperacionResultado resultado = new OperacionResultado(true, 
                ConstantesMensajesSistema.ERROR_REGISTRAR_DOCUMENTO);
        
        String consultaDocumento = "INSERT INTO documentosGenerados (tipoOficio, nombreArchivo, "
                + "rutaArchivo, fechaEmision, idEstudiante, idUsuarioGenerador) "
                + "VALUES (?, ?, ?, NOW(), ?, ?)";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consultaDocumento)) {

            sentencia.setString(1, documento.getTipoOficio());
            sentencia.setString(2, documento.getNombreArchivo());
            sentencia.setString(3, documento.getRutaArchivo());
            sentencia.setInt(4, documento.getIdEstudiante());
            sentencia.setInt(5, documento.getIdUsuarioGenerador());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > SIN_FILAS) {
                resultado.setError(false);
                resultado.setMensaje(ConstantesMensajesSistema.DOCUMENTO_REGISTRADO);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE,LOG_ERROR_REGISTRO, ex);
            throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
        }
        return resultado;
    }

    @Override
    public List<String[]> obtenerDatosReporte(TipoReporte tipoReporte, Date fechaInicio, 
            Date fechaFin) throws BaseDatosException {
        
        List<String[]> filas = new ArrayList<>();
        String consulta = obtenerConsultaReporte(tipoReporte);
        
        if (consulta != null) {
            try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
                    PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                
                if (tipoReporte != TipoReporte.CURSOS) {
                    sentencia.setDate(1, fechaInicio);
                    sentencia.setDate(2,fechaFin);
                }
                
                try (ResultSet resultados = sentencia.executeQuery()) {
                    while (resultados.next()) {
                        String[] fila = new String[COLUMNAS_REPORTE];
                        fila[0] = resultados.getString(1);
                        fila[1] = resultados.getString(2);
                        fila[2] = resultados.getString(3);
                        fila[3] = resultados.getString(4);
                        filas.add(fila);
                    }
                }
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, LOG_ERROR_REPORTE, ex);
                throw new BaseDatosException(ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, ex);
            }
        }
        
        return filas;
    }
    
    private String obtenerConsultaReporte(TipoReporte tipoReporte) {
        if (tipoReporte == null) {
            return null;
        }
        
        switch(tipoReporte) {
            case ASISTENCIAS:
                return "SELECT e.matricula, CONCAT(u.nombre, ' ', u.apellidoPaterno) AS estudiante, "
                        + "DATE_FORMAT(a.fechaHora, '%d/%m/%Y %H:%i') AS fecha, "
                        + "a.tipoRegistro FROM asistencias a "
                        + "INNER JOIN estudiantes e ON a.idEstudiante = e.idEstudiante "
                        + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                        + "WHERE DATE(a.fechaHora) BETWEEN ? AND ? "
                        + "ORDER BY a.fechaHora DESC";
            case CURSOS:
                return "SELECT c.claveCurso, c.nombreCurso, c.periodo, c.estatus "
                        + "FROM cursos c "
                        + "ORDER BY c.nombreCurso ASC";
            case GUARDIAS:
                return "SELECT e.matricula, g.nombreGuardia, "
                        + "CONCAT(g.horasProgramadas, ' hrs') AS horas, g.estatus "
                        + "FROM guardias g "
                        + "INNER JOIN estudiantes e ON g.idEstudiante = e.idEstudiante "
                        + "WHERE DATE(g.fechaInicio) BETWEEN ? AND ? "
                        + "ORDER BY g.fechaInicio DESC";
            default:
                return null;
        }
    }
}
