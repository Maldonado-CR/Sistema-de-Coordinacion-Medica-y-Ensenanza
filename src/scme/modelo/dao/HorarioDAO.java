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
import scme.dominio.contrato.IHorarioRepositorio;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.Horario;
import scme.modelo.ConexionBaseDatos;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class HorarioDAO implements IHorarioRepositorio {

    private static final Logger LOGGER = Logger.getLogger(HorarioDAO.class.getName());

    private static final int VALOR_INICIAL_PARAMETRO = 1;
    private static final int ID_INVALIDO = 0;
    private static final String ESTATUS_HORARIO_ACTIVO = "Activo";
    private static final String ESTATUS_INSCRIPCION_ACTIVA = "Inscrito";
    private static final String FILTRO_TODOS = "Todos";

    @Override
    public int obtenerIdEstudiantePorUsuario(int idUsuario) throws BaseDatosException {
        int idEstudiante = ID_INVALIDO;
        String consulta = "SELECT idEstudiante FROM estudiantes WHERE idUsuario = ? LIMIT 1";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(VALOR_INICIAL_PARAMETRO, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    idEstudiante = resultado.getInt("idEstudiante");
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al obtener el identificador del estudiante en sesión.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return idEstudiante;
    }

    @Override
    public List<Horario> obtenerHorariosPorEstudiante(int idEstudiante) throws BaseDatosException {
        List<Horario> horarios = new ArrayList<Horario>();
        String consulta = "SELECT h.idHorario, h.diaSemana, "
                + "TIME_FORMAT(h.horaInicio, '%H:%i') AS horaInicio, "
                + "TIME_FORMAT(h.horaFin, '%H:%i') AS horaFin, "
                + "h.estatus, h.idEstudiante, "
                + "CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) AS nombreCompleto, "
                + "h.idArea, CONCAT('Área: ', a.nombreArea) AS actividad "
                + "FROM horarios h "
                + "INNER JOIN estudiantes e ON h.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN areas a ON h.idArea = a.idArea "
                + "WHERE h.idEstudiante = ? AND h.estatus = ? "
                + "UNION ALL "
                + "SELECT hc.idHorarioCurso AS idHorario, hc.diaSemana, "
                + "TIME_FORMAT(hc.horaInicio, '%H:%i') AS horaInicio, "
                + "TIME_FORMAT(hc.horaFin, '%H:%i') AS horaFin, "
                + "c.estatus, i.idEstudiante, "
                + "CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) AS nombreCompleto, "
                + "0 AS idArea, CONCAT('Curso: ', c.nombreCurso) AS actividad "
                + "FROM horariosCursos hc "
                + "INNER JOIN cursos c ON hc.idCurso = c.idCurso "
                + "INNER JOIN inscripciones i ON c.idCurso = i.idCurso "
                + "INNER JOIN estudiantes e ON i.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "WHERE i.idEstudiante = ? AND i.estatus = ? AND c.estatus = ? "
                + "ORDER BY horaInicio ASC, horaFin ASC";
        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idEstudiante);
            sentencia.setString(indiceParametro++, ESTATUS_HORARIO_ACTIVO);
            sentencia.setInt(indiceParametro++, idEstudiante);
            sentencia.setString(indiceParametro++, ESTATUS_INSCRIPCION_ACTIVA);
            sentencia.setString(indiceParametro++, ESTATUS_HORARIO_ACTIVO);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Horario horario = new Horario();
                    horario.setIdHorario(resultado.getInt("idHorario"));
                    horario.setDiaSemana(resultado.getString("diaSemana"));
                    horario.setHoraInicio(resultado.getString("horaInicio"));
                    horario.setHoraFin(resultado.getString("horaFin"));
                    horario.setEstatus(resultado.getString("estatus"));
                    horario.setIdEstudiante(resultado.getInt("idEstudiante"));
                    horario.setNombreEstudiante(resultado.getString("nombreCompleto").trim());
                    horario.setIdArea(resultado.getInt("idArea"));
                    horario.setNombreArea(resultado.getString("actividad"));
                    horarios.add(horario);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al consultar el horario semanal del estudiante.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return horarios;
    }

    @Override
    public List<Guardia> obtenerGuardiasPorEstudiante(int idEstudiante, String filtroEstado)
            throws BaseDatosException {
        List<Guardia> guardias = new ArrayList<Guardia>();
        boolean aplicaFiltroEstado = (filtroEstado != null
                && !filtroEstado.trim().isEmpty()
                && !FILTRO_TODOS.equalsIgnoreCase(filtroEstado.trim()));
        String consulta = aplicaFiltroEstado
                ? "SELECT g.idGuardia, g.nombreGuardia, "
                + "DATE_FORMAT(g.fechaInicio, '%Y-%m-%d %H:%i') AS fechaInicio, "
                + "DATE_FORMAT(g.fechaFin, '%Y-%m-%d %H:%i') AS fechaFin, "
                + "g.horasProgramadas, g.estatus, g.idEstudiante, e.matricula, "
                + "CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) AS nombreCompleto, g.idArea, a.nombreArea "
                + "FROM guardias g "
                + "INNER JOIN estudiantes e ON g.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN areas a ON g.idArea = a.idArea "
                + "WHERE g.idEstudiante = ? AND g.estatus = ? ORDER BY g.fechaInicio DESC"
                : "SELECT g.idGuardia, g.nombreGuardia, "
                + "DATE_FORMAT(g.fechaInicio, '%Y-%m-%d %H:%i') AS fechaInicio, "
                + "DATE_FORMAT(g.fechaFin, '%Y-%m-%d %H:%i') AS fechaFin, "
                + "g.horasProgramadas, g.estatus, g.idEstudiante, e.matricula, "
                + "CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', "
                + "IFNULL(u.apellidoMaterno, '')) AS nombreCompleto, g.idArea, a.nombreArea "
                + "FROM guardias g "
                + "INNER JOIN estudiantes e ON g.idEstudiante = e.idEstudiante "
                + "INNER JOIN usuarios u ON e.idUsuario = u.idUsuario "
                + "INNER JOIN areas a ON g.idArea = a.idArea "
                + "WHERE g.idEstudiante = ? ORDER BY g.fechaInicio DESC";

        try (Connection conexion = ConexionBaseDatos.obtenerConexionBaseDatos();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            int indiceParametro = VALOR_INICIAL_PARAMETRO;
            sentencia.setInt(indiceParametro++, idEstudiante);
            if (aplicaFiltroEstado) {
                sentencia.setString(indiceParametro++, filtroEstado.trim());
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Guardia guardia = new Guardia();
                    guardia.setIdGuardia(resultado.getInt("idGuardia"));
                    guardia.setNombreGuardia(resultado.getString("nombreGuardia"));
                    guardia.setFechaInicio(resultado.getString("fechaInicio"));
                    guardia.setFechaFin(resultado.getString("fechaFin"));
                    guardia.setHorasProgramadas(resultado.getInt("horasProgramadas"));
                    guardia.setEstatus(resultado.getString("estatus"));
                    guardia.setIdEstudiante(resultado.getInt("idEstudiante"));
                    guardia.setMatriculaEstudiante(resultado.getString("matricula"));
                    guardia.setNombreEstudiante(resultado.getString("nombreCompleto").trim());
                    guardia.setIdArea(resultado.getInt("idArea"));
                    guardia.setNombreArea(resultado.getString("nombreArea"));
                    guardias.add(guardia);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.log(Level.SEVERE,
                    "Error al consultar guardias programadas del estudiante.", excepcion);
            throw new BaseDatosException(
                    ConstantesMensajesSistema.ERROR_CONEXION_BASEDATOS, excepcion);
        }
        return guardias;
    }
}