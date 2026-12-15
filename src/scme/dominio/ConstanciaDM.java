/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.mail.MessagingException;
import scme.dominio.contrato.IConstanciaRepositorio;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusConstancia;
import scme.modelo.excepciones.BaseDatosException;
import scme.modelo.servicio.ServicioCorreo;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 *
 * @author Maria Jose
 */
public class ConstanciaDM {
    
    private static final int ID_INVALIDO = 0;
    private static final long TAMANO_MAXIMO_BYTES = 10L * 1024L * 1024L;
    private static final long TAMANO_MINIMO_BYTES = 0L;
    private static final String EXTENSION_PDF = ".pdf";
    
    private final IConstanciaRepositorio contrato;
    
    public ConstanciaDM(IConstanciaRepositorio contrato) {
        this.contrato = contrato;
    }
    
    public OperacionResultado registrarConstancia(Constancia constancia) throws BaseDatosException {
        
        OperacionResultado resultado;
        
        if (!sonDatosRegistroValidos(constancia)) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_CONSTANCIA);
        } else if (!esArchivoPdf(constancia.getNombreArchivo(), constancia.getRutaArchivo())) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.FORMATO_ARCHIVO_PDF_INVALIDO);
        } else {
            File archivo = new File(constancia.getRutaArchivo().trim());
            
            if (!archivo.exists() || !archivo.isFile()) {
                resultado = new OperacionResultado(true, 
                        ConstantesMensajesSistema.ARCHIVO_CONSTANCIA_NO_ENCONTRADO);
            } else if (archivo.length() <= TAMANO_MINIMO_BYTES || archivo.length() 
                    > TAMANO_MAXIMO_BYTES) {
                resultado = new OperacionResultado(true, 
                        ConstantesMensajesSistema.TAMANO_ARCHIVO_PDF_EXCEDIDO);
            } else if (contrato.existeConstanciaPorInscripcion(constancia.getIdInscripcion())) {
                resultado = new OperacionResultado(true, 
                        ConstantesMensajesSistema.CONSTANCIA_DUPLICADA_INSCRIPCION);
            } else {
                normalizarDatosRegistro(constancia);
                resultado = contrato.registrarConstancia(constancia);
            }
        }
        
        return resultado;
    }
    
    public OperacionResultado validarConstancia(Constancia constancia) throws BaseDatosException {
        
        OperacionResultado resultado;
        
        if (!sonDatosValidacionValidos(constancia)) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.DATOS_VALIDACION_CONSTANCIA_INVALIDOS);
        } else if (!esDictamenValido(constancia.getEstatusValidacion())) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.ESTATUS_VALIDACION_INVALIDO);
        } else {
            normalizarDatosValidacion(constancia);
            resultado = contrato.validarConstancia(constancia);
            
            if (!resultado.isError() && Utilidades.esTextoValido(constancia.getCorreoEstudiante())) {
                notificarValidacionPorCorreo(constancia, resultado);
            }
        }
        
        return resultado;
    }
    
    public List<Constancia> obtenerConstanciasPorEstatus(String estatus) throws BaseDatosException {
        
        List<Constancia> constancias = new ArrayList<>();
        EstatusConstancia estatusEnum = EstatusConstancia.obtenerPorDescripcion(estatus);
        
        if (estatusEnum != null) {
            constancias = contrato.obtenerConstanciasPorEstatus(estatusEnum.getDescripcion());
        }
        
        return constancias;
    }
    
    public List<Constancia> obtenerTodasLasConstancias() throws BaseDatosException {
        return contrato.obtenerTodasLasConstancias();
    }
    
    private void notificarValidacionPorCorreo(Constancia constancia, OperacionResultado resultado) {
        try {
            ServicioCorreo.enviarCorreoValidacionConstancia(
                    constancia.getCorreoEstudiante().trim(),
                    constancia.getNombreEstudiante(),
                    constancia.getNombreCurso(),
                    constancia.getEstatusValidacion(),
                    constancia.getComentarios());
        } catch (MessagingException ex) {
            resultado.setMensaje(ConstantesMensajesSistema.CONSTANCIA_VALIDADA_SIN_CORREO);
        }
    }
    
    private boolean sonDatosRegistroValidos(Constancia constancia) {
        return constancia != null
                && constancia.getIdInscripcion() > ID_INVALIDO
                && Utilidades.esTextoValido(constancia.getNombreArchivo())
                && Utilidades.esTextoValido(constancia.getRutaArchivo());
    }
    
    private boolean esArchivoPdf(String nombreArchivo, String rutaArchivo) {
        String nombre = nombreArchivo.trim().toLowerCase();
        String ruta = rutaArchivo.trim().toLowerCase();
        return nombre.endsWith(EXTENSION_PDF) && ruta.endsWith(EXTENSION_PDF);
    }
    
    private boolean sonDatosValidacionValidos(Constancia constancia) {
        return constancia != null
                && constancia.getIdConstancia() > ID_INVALIDO
                && constancia.getIdUsuarioRevisor() != null
                && constancia.getIdUsuarioRevisor() > ID_INVALIDO
                && Utilidades.esTextoValido(constancia.getEstatusValidacion());
    }
    
    private boolean esDictamenValido(String estatusValidacion) {
        EstatusConstancia estatus = EstatusConstancia.obtenerPorDescripcion(estatusValidacion);
        return estatus == EstatusConstancia.APROBADA || estatus == EstatusConstancia.RECHAZADA;
    }
    
    private void normalizarDatosRegistro(Constancia constancia) {
        constancia.setNombreArchivo(constancia.getNombreArchivo().trim());
        constancia.setRutaArchivo(constancia.getRutaArchivo().trim());
        constancia.setEstatusValidacion(EstatusConstancia.PENDIENTE.getDescripcion());
    }
    
    private void normalizarDatosValidacion(Constancia constancia) {
        EstatusConstancia estatus = EstatusConstancia.obtenerPorDescripcion(constancia.getEstatusValidacion());
        constancia.setEstatusValidacion(estatus.getDescripcion());
        
        String comentarios = constancia.getComentarios();
        constancia.setComentarios(Utilidades.esTextoValido(comentarios) ? comentarios.trim() 
                : null);
    }
}
