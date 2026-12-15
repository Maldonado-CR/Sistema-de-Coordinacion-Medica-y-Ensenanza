/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import scme.dominio.contrato.ICursoRepositorio;
import scme.dominio.pojo.Curso;
import scme.dominio.pojo.HorarioCurso;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 *
 * @author cinth
 */
public class CursoDM {

    private static final int ID_INVALIDO = 0;
    private static final int MAX_CURSOS_POR_PERIODO = 15;
    private static final int CUPO_MINIMO = 1;
    private static final int CUPO_MAXIMO_PERMITIDO = 50;
    private static final String ESTATUS_CURSO_ACTIVO = "Activo";
    private static final String SEPARADOR_BLOQUES = " | ";
    private static final Pattern PATRON_CONTIENE_LETRAS =
            Pattern.compile(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*");

    private final ICursoRepositorio contrato;

    public CursoDM(ICursoRepositorio contrato) {
        this.contrato = contrato;
    }

    public OperacionResultado registrarCurso(Curso curso, int idUsuarioEjecutor)
            throws BaseDatosException {
        OperacionResultado resultado;

        if (!sonDatosObligatoriosValidos(curso, idUsuarioEjecutor)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_CURSO);
        } else if (!esNombreCursoValido(curso.getNombreCurso())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.NOMBRE_CURSO_INVALIDO);
        } else if (!sonBloquesHorarioValidos(curso.getHorarios())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.RANGO_HORA_CURSO_INVALIDO);
        } else if (tieneEmpalmeInterno(curso.getHorarios())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CURSO_EMPALME_HORARIO);
        } else if (!esCupoValido(curso.getCupoMaximo())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CUPO_CURSO_INVALIDO);
        } else {
            String nombreNormalizado = curso.getNombreCurso().trim();
            String periodoNormalizado = curso.getPeriodo().trim();
            int totalCursosPeriodo = contrato.contarCursosPorPeriodo(periodoNormalizado);

            if (totalCursosPeriodo >= MAX_CURSOS_POR_PERIODO) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.LIMITE_CURSOS_PERIODO);
            } else if (contrato.existeCursoEnPeriodo(nombreNormalizado, periodoNormalizado)) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.CURSO_DUPLICADO_PERIODO);
            } else {
                List<Curso> cursosActivosPeriodo = obtenerCursosActivosDelPeriodo(
                        periodoNormalizado);

                if (existeEmpalmeHorarioCurso(curso, cursosActivosPeriodo)) {
                    resultado = new OperacionResultado(true,
                            ConstantesMensajesSistema.CURSO_EMPALME_HORARIO);
                } else {
                    curso.setNombreCurso(nombreNormalizado);
                    curso.setPeriodo(periodoNormalizado);
                    curso.setHorario(construirResumenHorario(curso.getHorarios()));
                    normalizarAtributosOpcionales(curso);

                    boolean cursoGuardado = contrato.registrarCurso(curso, idUsuarioEjecutor);

                    if (cursoGuardado) {
                        resultado = new OperacionResultado(false,
                                ConstantesMensajesSistema.CURSO_REGISTRADO);
                    } else {
                        resultado = new OperacionResultado(true,
                                ConstantesMensajesSistema.ERROR_REGISTRO_CURSO);
                    }
                }
            }
        }

        return resultado;
    }

    public boolean existeEmpalmeHorarioCurso(Curso nuevoCurso, List<Curso> cursosActivosPeriodo) {
        for (HorarioCurso bloqueNuevo : nuevoCurso.getHorarios()) {
            for (Curso existente : cursosActivosPeriodo) {
                for (HorarioCurso bloqueExistente : existente.getHorarios()) {
                    if (bloquesSeEmpalman(bloqueNuevo, bloqueExistente)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public List<Curso> obtenerCursosActivos() throws BaseDatosException {
        return contrato.obtenerCursosActivos();
    }

    private boolean tieneEmpalmeInterno(List<HorarioCurso> bloques) {
        for (int i = 0; i < bloques.size(); i++) {
            for (int j = i + 1; j < bloques.size(); j++) {
                if (bloquesSeEmpalman(bloques.get(i), bloques.get(j))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean bloquesSeEmpalman(HorarioCurso primero, HorarioCurso segundo) {
        if (primero.getDiaSemana() == null || segundo.getDiaSemana() == null
                || !primero.getDiaSemana().trim().equalsIgnoreCase(segundo.getDiaSemana().trim())) {
            return false;
        }
        LocalTime inicioPrimero = LocalTime.parse(primero.getHoraInicio().trim());
        LocalTime finPrimero = LocalTime.parse(primero.getHoraFin().trim());
        LocalTime inicioSegundo = LocalTime.parse(segundo.getHoraInicio().trim());
        LocalTime finSegundo = LocalTime.parse(segundo.getHoraFin().trim());
        return inicioPrimero.isBefore(finSegundo) && finPrimero.isAfter(inicioSegundo);
    }

    private String construirResumenHorario(List<HorarioCurso> bloques) {
        List<String> descripciones = new ArrayList<String>();
        for (HorarioCurso bloque : bloques) {
            descripciones.add(bloque.toString());
        }
        return String.join(SEPARADOR_BLOQUES, descripciones);
    }

    private List<Curso> obtenerCursosActivosDelPeriodo(String periodo) throws BaseDatosException {
        List<Curso> activos = contrato.obtenerCursosActivos();
        List<Curso> delPeriodo = new ArrayList<Curso>();
        for (Curso curso : activos) {
            if (curso.getPeriodo() != null
                    && periodo.equalsIgnoreCase(curso.getPeriodo().trim())) {
                delPeriodo.add(curso);
            }
        }
        return delPeriodo;
    }

    private boolean sonDatosObligatoriosValidos(Curso curso, int idUsuarioEjecutor) {
        return curso != null
                && Utilidades.esTextoValido(curso.getNombreCurso())
                && Utilidades.esTextoValido(curso.getPeriodo())
                && curso.getHorarios() != null
                && !curso.getHorarios().isEmpty()
                && idUsuarioEjecutor > ID_INVALIDO;
    }

    private boolean esNombreCursoValido(String nombre) {
        return Utilidades.esTextoValido(nombre)
                && PATRON_CONTIENE_LETRAS.matcher(nombre.trim()).matches();
    }

    private boolean sonBloquesHorarioValidos(List<HorarioCurso> bloques) {
        for (HorarioCurso bloque : bloques) {
            if (bloque == null
                    || !Utilidades.esTextoValido(bloque.getDiaSemana())
                    || !Utilidades.esTextoValido(bloque.getHoraInicio())
                    || !Utilidades.esTextoValido(bloque.getHoraFin())) {
                return false;
            }
            try {
                LocalTime inicio = LocalTime.parse(bloque.getHoraInicio().trim());
                LocalTime fin = LocalTime.parse(bloque.getHoraFin().trim());
                if (!fin.isAfter(inicio)) {
                    return false;
                }
            } catch (DateTimeParseException excepcion) {
                return false;
            }
        }
        return true;
    }

    private boolean esCupoValido(int cupo) {
        return cupo >= CUPO_MINIMO && cupo <= CUPO_MAXIMO_PERMITIDO;
    }

    private void normalizarAtributosOpcionales(Curso curso) {
        if (curso.getClaveCurso() != null) {
            curso.setClaveCurso(curso.getClaveCurso().trim());
        }
        if (curso.getDescripcion() != null) {
            String descripcionLimpia = curso.getDescripcion().trim();
            curso.setDescripcion(descripcionLimpia.isEmpty() ? null : descripcionLimpia);
        }
        if (curso.getEstatus() == null || curso.getEstatus().trim().isEmpty()) {
            curso.setEstatus(ESTATUS_CURSO_ACTIVO);
        } else {
            curso.setEstatus(curso.getEstatus().trim());
        }
        Integer idTutor = curso.getIdPersonalTutor();
        if (idTutor != null && idTutor <= ID_INVALIDO) {
            curso.setIdPersonalTutor(null);
        }
    }
}