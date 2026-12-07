/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import scme.dominio.contrato.IAsistenciaRepositorio;
import scme.dominio.pojo.Asistencia;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.TipoRegistroAsistencia;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 *
 * @author Maria Jose
 */
public class AsistenciaDM {
    
    private static final int ID_INVALIDO = 0;
    private static final String ORIGEN_NORMAL = "Normal";
    private static final String ORIGEN_EXTEMPORANEA = "Extemporánea";
    
    private final IAsistenciaRepositorio contrato;
    
    public AsistenciaDM(IAsistenciaRepositorio contrato) {
        this.contrato = contrato;
    }
    
    public OperacionResultado registrarAsistencia(Asistencia asistencia) throws BaseDatosException {
        
        OperacionResultado resultado;
        
        if (!sonDatosBasicosValidos(asistencia)) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ASISTENCIA);
        } else if (!esTipoRegistroValido(asistencia.getTipoRegistro())) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.TIPO_REGISTRO_ASISTENCIA_INVALIDO);
        } else if (!esOrigenValido(asistencia.getOrigen())) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.ORIGEN_ASISTENCIA_INVALIDO);
        } else if (esExtemporanea(asistencia.getOrigen()) && 
                !sonDatosExtemporaneosValidos(asistencia)) {
            resultado = new OperacionResultado(true, 
                    ConstantesMensajesSistema.DATOS_EXTEMPORANEA_OBLIGATORIOS);
        } else {
            TipoRegistroAsistencia tipoEnum = TipoRegistroAsistencia.obtenerPorDescripcion(asistencia.getTipoRegistro());
            
            String tipoNormalizado = tipoEnum.getDescripcion();
            String ultimoTipo = contrato.obtenerUltimoTipoRegistro(asistencia.getIdEstudiante());
            
            if (esEntradaDuplicada(tipoNormalizado, ultimoTipo)) {
                resultado = new OperacionResultado(true, 
                        ConstantesMensajesSistema.ASISTENCIA_ENTRADA_DUPLICADA);
            } else if (esSalidaSinEntrada(tipoNormalizado, ultimoTipo)) {
                resultado = new OperacionResultado(true, 
                        ConstantesMensajesSistema.ASISTENCIA_SALIDA_SIN_ENTRADA);
            } else {
                normalizarDatosAsistencia(asistencia, tipoNormalizado);
                resultado = contrato.registrarAsistencia(asistencia);
            }
        }
        
        return resultado;
    }
    
    public String obtenerUltimoTipoRegistro(int idEstudiante) throws BaseDatosException {
        
        String ultimoTipo = null;
        if (idEstudiante > ID_INVALIDO) {
            ultimoTipo = contrato.obtenerUltimoTipoRegistro(idEstudiante);
        }
        
        return ultimoTipo;
    }
    
    private boolean sonDatosBasicosValidos(Asistencia asistencia) {
        return asistencia != null
                && asistencia.getIdEstudiante() > ID_INVALIDO
                && Utilidades.esTextoValido(asistencia.getTipoRegistro())
                && Utilidades.esTextoValido(asistencia.getOrigen());
    }
    
    private boolean esTipoRegistroValido(String tipoRegistro) {
        return TipoRegistroAsistencia.obtenerPorDescripcion(tipoRegistro) != null;
    }
    
    private boolean esOrigenValido(String origen) {
        String valor = origen.trim();
        return ORIGEN_NORMAL.equals(valor) || ORIGEN_EXTEMPORANEA.equals(valor);
    }
    
    private boolean esExtemporanea(String origen) {
        return ORIGEN_EXTEMPORANEA.equals(origen.trim());
    }
    
    private boolean sonDatosExtemporaneosValidos(Asistencia asistencia) {
        return asistencia.getFechaHora() != null
                && Utilidades.esTextoValido(asistencia.getMotivoExtemporanea())
                && asistencia.getIdUsuarioAdminRegistro() != null
                && asistencia.getIdUsuarioAdminRegistro() > ID_INVALIDO;
    }
    
    private boolean esEntradaDuplicada(String tipoNuevo, String ultimoTipo) {
        String entrada = TipoRegistroAsistencia.ENTRADA.getDescripcion();
        return entrada.equalsIgnoreCase(tipoNuevo) && entrada.equalsIgnoreCase(ultimoTipo);
    }
    
    private boolean esSalidaSinEntrada(String tipoNuevo, String ultimoTipo) {
        String entrada = TipoRegistroAsistencia.ENTRADA.getDescripcion();
        String salida = TipoRegistroAsistencia.SALIDA.getDescripcion();
        return salida.equalsIgnoreCase(tipoNuevo) && !entrada.equalsIgnoreCase(ultimoTipo);
    }
    
    private void normalizarDatosAsistencia(Asistencia asistencia, String tipoNormalizado) {
        
        String origenNormalizado = asistencia.getOrigen().trim();
        asistencia.setTipoRegistro(tipoNormalizado);
        asistencia.setOrigen(origenNormalizado);
        
        if (ORIGEN_EXTEMPORANEA.equals(origenNormalizado)) {
            asistencia.setMotivoExtemporanea(asistencia.getMotivoExtemporanea().trim());
        } else {
            asistencia.setMotivoExtemporanea(null);
            asistencia.setIdUsuarioAdminRegistro(null);
        }
    }
}
