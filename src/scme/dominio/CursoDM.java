/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.util.List;
import scme.dominio.contrato.ICursoRepositorio;
import scme.dominio.pojo.Curso;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class CursoDM {
    private static final int ID_INVALIDO = 0;
    private static final int CUPO_MINIMO = 0;
    private static final int MAX_CURSOS_POR_PERIODO = 15;
    private static final String ESTATUS_CURSO_ACTIVO = "Activo";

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
        } else if (curso.getCupoMaximo() <= CUPO_MINIMO) {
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
                curso.setNombreCurso(nombreNormalizado);
                curso.setHorario(curso.getHorario().trim());
                curso.setPeriodo(periodoNormalizado);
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

        return resultado;
    }

    private boolean sonDatosObligatoriosValidos(Curso curso, int idUsuarioEjecutor) {
        return curso != null
                && curso.getNombreCurso() != null
                && !curso.getNombreCurso().trim().isEmpty()
                && curso.getHorario() != null
                && !curso.getHorario().trim().isEmpty()
                && curso.getPeriodo() != null
                && !curso.getPeriodo().trim().isEmpty()
                && idUsuarioEjecutor > ID_INVALIDO;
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
    
    public List<Curso> obtenerCursosActivos() throws BaseDatosException {
        return contrato.obtenerCursosActivos();
    }
}
