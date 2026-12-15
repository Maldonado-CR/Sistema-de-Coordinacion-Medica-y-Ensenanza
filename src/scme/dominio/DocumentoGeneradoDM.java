/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.io.File;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import scme.dominio.contrato.IDocumentoGeneradoRepositorio;
import scme.dominio.pojo.DocumentoGenerado;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.TipoReporte;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 *
 * @author Maria Jose
 */
public class DocumentoGeneradoDM {
    
    private static final int ID_INVALIDO = 0;
    private static final long TAMANO_MINIMO_BYTES = 0L;
    private static final String EXTENSION_PDF = ".pdf";

    private final IDocumentoGeneradoRepositorio contrato;

    public DocumentoGeneradoDM(IDocumentoGeneradoRepositorio contrato) {
        this.contrato = contrato;
    }

    public OperacionResultado registrarDocumentoGenerado(DocumentoGenerado documento)
            throws BaseDatosException {
        OperacionResultado resultado;

        if (!sonDatosDocumentoValidos(documento)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_DOCUMENTO);
        } else if (!esArchivoPdf(documento.getNombreArchivo(), documento.getRutaArchivo())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.FORMATO_ARCHIVO_PDF_INVALIDO);
        } else {
            File archivo = new File(documento.getRutaArchivo().trim());

            if (!archivo.exists() || !archivo.isFile()
                    || archivo.length() <= TAMANO_MINIMO_BYTES) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.ARCHIVO_DOCUMENTO_NO_ENCONTRADO);
            } else {
                normalizarDatosDocumento(documento);
                resultado = contrato.registrarDocumentoGenerado(documento);
            }
        }

        return resultado;
    }
    
    public List<String[]> obtenerDatosReporte(TipoReporte tipoReporte, Date fechaInicio, 
            Date fechaFin) throws BaseDatosException {
        
        List<String[]> filas = new ArrayList<>();
        
        if (tipoReporte != null && fechaInicio != null && fechaFin != null && 
                !fechaFin.before(fechaInicio)) {
            filas = contrato.obtenerDatosReporte(tipoReporte, fechaInicio, fechaFin);
        }
        
        return filas;
    }

    private boolean sonDatosDocumentoValidos(DocumentoGenerado documento) {
        return documento != null
                && documento.getIdEstudiante() > ID_INVALIDO
                && documento.getIdUsuarioGenerador() > ID_INVALIDO
                && Utilidades.esTextoValido(documento.getTipoOficio())
                && Utilidades.esTextoValido(documento.getNombreArchivo())
                && Utilidades.esTextoValido(documento.getRutaArchivo());
    }

    private boolean esArchivoPdf(String nombreArchivo, String rutaArchivo) {
        String nombre = nombreArchivo.trim().toLowerCase();
        String ruta = rutaArchivo.trim().toLowerCase();
        return nombre.endsWith(EXTENSION_PDF) && ruta.endsWith(EXTENSION_PDF);
    }

    private void normalizarDatosDocumento(DocumentoGenerado documento) {
        documento.setTipoOficio(documento.getTipoOficio().trim());
        documento.setNombreArchivo(documento.getNombreArchivo().trim());
        documento.setRutaArchivo(documento.getRutaArchivo().trim());
    }
}
