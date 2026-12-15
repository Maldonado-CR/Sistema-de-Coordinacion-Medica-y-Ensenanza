/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.util.ArrayList;
import java.util.List;
import scme.dominio.contrato.IInscripcionRepositorio;
import scme.dominio.pojo.Inscripcion;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusInscripcion;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class InscripcionDM {
    
    private static final int ID_INVALIDO = 0;
    private static final double CALIFICACION_MINIMA = 0.0;
    private static final double CALIFICACION_MAXIMA = 10.0;
    private static final double CALIFICACION_APROBATORIA = 6.0;

    private final IInscripcionRepositorio contrato;

    public InscripcionDM(IInscripcionRepositorio contrato) {
        this.contrato = contrato;
    }

    public OperacionResultado asignarCalificacion(int idInscripcion, Double calificacionFinal)
            throws BaseDatosException {
        OperacionResultado resultado;

        if (idInscripcion <= ID_INVALIDO) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.INSCRIPCION_INVALIDA);
        } else if (calificacionFinal == null) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CALIFICACION_OBLIGATORIA);
        } else if (!esCalificacionValida(calificacionFinal)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CALIFICACION_FUERA_DE_RANGO);
        } else {
            String estatus = determinarEstatus(calificacionFinal);
            resultado = contrato.asignarCalificacion(idInscripcion, calificacionFinal, estatus);
        }

        return resultado;
    }

    public List<Inscripcion> obtenerInscripcionesPorCurso(int idCurso)
            throws BaseDatosException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        if (idCurso > ID_INVALIDO) {
            inscripciones = contrato.obtenerInscripcionesPorCurso(idCurso);
        }
        return inscripciones;
    }

    private boolean esCalificacionValida(double calificacion) {
        return calificacion >= CALIFICACION_MINIMA && calificacion <= CALIFICACION_MAXIMA;
    }

    private String determinarEstatus(double calificacion) {
        return calificacion >= CALIFICACION_APROBATORIA
                ? EstatusInscripcion.APROBADO.getDescripcion()
                : EstatusInscripcion.REPROBADO.getDescripcion();
    }
    
    public List<Inscripcion> obtenerInscripcionesPorUsuario(int idUsuario) throws 
            BaseDatosException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        
        if (idUsuario > ID_INVALIDO) {
            inscripciones = contrato.obtenerInscripcionesPorUsuario(idUsuario);
        }
        
        return inscripciones;
    }
}
