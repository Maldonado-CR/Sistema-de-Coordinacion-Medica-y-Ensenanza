/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.util.Date;
import scme.dominio.contrato.IAsignacionTutorRepositorio;
import scme.dominio.pojo.AsignacionTutor;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusAsignacion;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author Maria Jose
 */
public class AsignacionTutorDM {
    
    private static final int ID_INVALIDO = 0;
    private static final int MAXIMO_TUTORADOS = 20;
    
    private final IAsignacionTutorRepositorio contrato;
    
    public AsignacionTutorDM(IAsignacionTutorRepositorio contrato) {
        this.contrato = contrato;
    }
    
    public OperacionResultado asignarTutor(AsignacionTutor asignacion, int idUsuarioEjecutor) 
    throws BaseDatosException {
        
        OperacionResultado resultado;
        
        if (!sonDatosAsignacionValidos(asignacion)) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ASIGNACION_TUTOR);
        } else if (!sonFechasValidas(asignacion.getFechaInicio(), asignacion.getFechaFin())) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.FECHAS_ASIGNACION_TUTOR_INVALIDAS);
        } else {
            int tutoradosActuales = contrato.contarTutoradosVigentes(asignacion.getIdPersonalTutor());
            
            if (tutoradosActuales >= MAXIMO_TUTORADOS) {
                resultado = new OperacionResultado(true, 
                        ConstantesMensajesSistema.TUTOR_SIN_CUPO);
            } else {
                asignacion.setEstatus(EstatusAsignacion.VIGENTE.getDescripcion());
                resultado = contrato.asignarTutor(asignacion, idUsuarioEjecutor);
            }
        }
        
        return resultado;
    }
    
    public int obtenerTutoradosVigentes(int idPersonalTutor) throws BaseDatosException {
        
        int totalTutorados = 0;
        
        if (idPersonalTutor > ID_INVALIDO) {
            totalTutorados = contrato.contarTutoradosVigentes(idPersonalTutor);
        }
        
        return totalTutorados;
    }
    
    private boolean sonDatosAsignacionValidos(AsignacionTutor asignacion) {
        return asignacion != null
                && asignacion.getIdEstudiante() > ID_INVALIDO
                && asignacion.getIdPersonalTutor() > ID_INVALIDO
                && asignacion.getFechaInicio() != null;
    }
    
    private boolean sonFechasValidas(Date fechaInicio, Date fechaFin) {
        
        boolean fechasValidas = true;
        
        if (fechaFin != null && !fechaFin.after(fechaInicio)) {
            fechasValidas = false;
        }
        
        return fechasValidas;
    }
}
