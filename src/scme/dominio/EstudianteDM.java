/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.util.Date;
import java.util.List;
import scme.dominio.contrato.IEstudianteRepositorio;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;
import scme.utilidades.ValidadorCampos;

/**
 *
 * @author Maria Jose
 */
public class EstudianteDM {
    
    private static final int ID_INVALIDO = 0;
    private final IEstudianteRepositorio contrato;
    
    public EstudianteDM(IEstudianteRepositorio contrato) {
        this.contrato = contrato;
    }
    
    public OperacionResultado registrarEstudiante(Usuario usuario, Estudiante estudiante, String password) 
            throws BaseDatosException {
        OperacionResultado resultado;
        
        if (!sonDatosRegistroValidos(usuario, estudiante, password)) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ESTUDIANTE);
        } else if (!ValidadorCampos.esMatriculaValida(estudiante.getMatricula())) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.MATRICULA_FORMATO_INVALIDO);
        } else if (!ValidadorCampos.esCorreoValido(usuario.getCorreo())) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.CORREO_FORMATO_INVALIDO);
        } else if (!ValidadorCampos.esContrasenaValida(password)) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.CONTRASENA_INVALIDA_PERSONAL);
        } else if (!sonFechasEstanciaValidas(estudiante.getFechaIngreso(), estudiante.getFechaEgreso())) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.FECHAS_ESTANCIA_INVALIDAS);
        } else {
            String matriculaNormalizada = estudiante.getMatricula().trim();
            String correoNormalizado = usuario.getCorreo().trim().toLowerCase();
            
            if (contrato.existeMatricula(matriculaNormalizada)) {
                resultado = new OperacionResultado(true, ConstantesMensajesSistema.MATRICULA_DUPLICADA);
            } else if (contrato.existeCorreo(correoNormalizado)) {
                resultado = new OperacionResultado(true, ConstantesMensajesSistema.CORREO_DUPLICADO);
            } else {
                normalizarDatosRegistro(usuario, estudiante, matriculaNormalizada, 
                        correoNormalizado);
                
                String passwordCifrado = Utilidades.generarCifradoSHA256(password);
                resultado = contrato.registrarEstudiante(usuario, estudiante, passwordCifrado);
            }
        }
        
        return resultado;
    }
    
    public Estudiante obtenerEstudiantePorMatricula(String matricula) throws BaseDatosException {
        
        Estudiante estudianteEncontrado = null;
        if (Utilidades.esTextoValido(matricula)) {
            estudianteEncontrado = contrato.obtenerEstudiantePorMatricula(matricula.trim());
        }
        
        return estudianteEncontrado;
    }
    
    public OperacionResultado modificarEstudiante(Estudiante estudiante) throws BaseDatosException {
        
        OperacionResultado resultado;
        
        if (!sonDatosModificacionValidos(estudiante)) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ESTUDIANTE);
        } else if (!ValidadorCampos.esCorreoValido(estudiante.getCorreo())) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.CORREO_FORMATO_INVALIDO);
        } else if (!sonFechasEstanciaValidas(estudiante.getFechaIngreso(), estudiante.getFechaEgreso())) {
            resultado = new OperacionResultado(true, ConstantesMensajesSistema.FECHAS_ESTANCIA_INVALIDAS);
        } else {
            String correoNormalizado = estudiante.getCorreo().trim().toLowerCase();
            
            if (contrato.existeCorreoEnOtroUsuario(correoNormalizado, estudiante.getIdUsuario())) {
                resultado = new OperacionResultado(true, ConstantesMensajesSistema.CORREO_DUPLICADO);
            } else {
                normalizarDatosModificacion(estudiante, correoNormalizado);
                resultado = contrato.modificarEstudiante(estudiante);
            }
        }
        
        return resultado;
    }
    
    private boolean sonDatosRegistroValidos(Usuario usuario, Estudiante estudiante, 
            String password) {
        return usuario != null
                && estudiante != null
                && Utilidades.esTextoValido(usuario.getNombre())
                && Utilidades.esTextoValido(usuario.getApellidoPaterno())
                && Utilidades.esTextoValido(usuario.getCorreo())
                && password != null
                && !password.isEmpty()
                && Utilidades.esTextoValido(estudiante.getMatricula())
                && Utilidades.esTextoValido(estudiante.getInstitucionProcedencia())
                && estudiante.getIdTipoEstudiante() > ID_INVALIDO
                && estudiante.getFechaIngreso() != null;
    }

    private boolean sonDatosModificacionValidos(Estudiante estudiante) {
        return estudiante != null
                && estudiante.getIdEstudiante() > ID_INVALIDO
                && estudiante.getIdUsuario() > ID_INVALIDO
                && Utilidades.esTextoValido(estudiante.getNombre())
                && Utilidades.esTextoValido(estudiante.getApellidoPaterno())
                && Utilidades.esTextoValido(estudiante.getCorreo())
                && Utilidades.esTextoValido(estudiante.getInstitucionProcedencia())
                && estudiante.getIdTipoEstudiante() > ID_INVALIDO
                && estudiante.getIdEstatus() > ID_INVALIDO
                && estudiante.getFechaIngreso() != null;
    }
    
    private boolean sonFechasEstanciaValidas(Date fechaIngreso, Date fechaEgreso) {
        
        boolean fechasValidas = true;
        
        if (fechaEgreso != null && !fechaEgreso.after(fechaIngreso)) {
            fechasValidas = false;
        }
        
        return fechasValidas;
    }
    
    private void normalizarDatosRegistro(Usuario usuario, Estudiante estudiante, 
            String matriculaNormalizada, String correoNormalizado) {
        
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setApellidoPaterno(usuario.getApellidoPaterno().trim());
        String apellidoMaterno = usuario.getApellidoMaterno();
        usuario.setApellidoMaterno(Utilidades.esTextoValido(apellidoMaterno) ? 
                apellidoMaterno.trim() : null);
        usuario.setCorreo(correoNormalizado);
        
        estudiante.setMatricula(matriculaNormalizada);
        estudiante.setInstitucionProcedencia(estudiante.getInstitucionProcedencia().trim());
    }
    
    private void normalizarDatosModificacion(Estudiante estudiante, String correoNormalizado) {
        estudiante.setNombre(estudiante.getNombre().trim());
        estudiante.setApellidoPaterno(estudiante.getApellidoPaterno().trim());
        String apellidoMaterno = estudiante.getApellidoMaterno();
        estudiante.setApellidoMaterno(Utilidades.esTextoValido(apellidoMaterno) ? 
                apellidoMaterno.trim() : null);
        estudiante.setCorreo(correoNormalizado);
        estudiante.setInstitucionProcedencia(estudiante.getInstitucionProcedencia().trim());
        String motivoBaja = estudiante.getMotivoBaja();
        estudiante.setMotivoBaja(Utilidades.esTextoValido(motivoBaja) ? 
                motivoBaja.trim() : null);
    }
    
    public List<Estudiante> obtenerEstudiantesActivos() throws BaseDatosException {
        return contrato.obtenerEstudiantesActivos();
    }
}
