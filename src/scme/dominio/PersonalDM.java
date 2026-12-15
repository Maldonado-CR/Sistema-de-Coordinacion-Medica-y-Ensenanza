/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.util.List;
import java.util.regex.Pattern;
import scme.dominio.contrato.IPersonalRepositorio;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 *
 * @author cinth
 */
public class PersonalDM {
    
    private static final int ID_INVALIDO = 0;
    private static final int SIN_EXCLUSION = 0;
    private static final int SIN_CUPO_TUTORADOS = 0;
    private static final int MIN_CUPO_TUTORADOS = 1;
    private static final int MAX_CUPO_TUTORADOS = 20;
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_CONTRASENA_ALFANUMERICA =
            Pattern.compile("^[A-Za-z0-9]{12,}$");

    private final IPersonalRepositorio contrato;

    public PersonalDM(IPersonalRepositorio contrato) {
        this.contrato = contrato;
    }

    public List<Rol> obtenerRolesPersonal() throws BaseDatosException {
        return contrato.obtenerRolesPersonal();
    }

    public List<EstatusUsuarioEnum> obtenerEstatusUsuario() throws BaseDatosException {
        return contrato.obtenerEstatusUsuario();
    }

    public OperacionResultado registrarPersonal(Personal personal, int idUsuarioEjecutor)
            throws BaseDatosException {
        OperacionResultado resultado;

        if (!sonDatosRegistroValidos(personal, idUsuarioEjecutor)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_PERSONAL);
        } else if (!esCorreoValido(personal.getCorreo())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CORREO_FORMATO_INVALIDO);
        } else if (!esContrasenaValida(personal.getPassword())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CONTRASENA_INVALIDA_PERSONAL);
        } else if (!esCupoTutorValido(personal)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CUPO_TUTORADOS_INVALIDO);
        } else {
            String correoNormalizado = personal.getCorreo().trim().toLowerCase();

            if (contrato.existeCorreo(correoNormalizado, SIN_EXCLUSION)) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.CORREO_DUPLICADO);
            } else {
                normalizarDatosPersonal(personal, correoNormalizado);
                personal.setPassword(Utilidades.generarCifradoSHA256(personal.getPassword()));

                boolean registroExitoso = contrato.registrarPersonal(personal, idUsuarioEjecutor);

                if (registroExitoso) {
                    resultado = new OperacionResultado(false,
                            ConstantesMensajesSistema.PERSONAL_REGISTRADO);
                } else {
                    resultado = new OperacionResultado(true,
                            ConstantesMensajesSistema.ERROR_REGISTRO_PERSONAL);
                }
            }
        }

        return resultado;
    }

    public Personal buscarPersonalPorCriterio(String criterio) throws BaseDatosException {
        Personal personalEncontrado = null;
        if (Utilidades.esTextoValido(criterio)) {
            personalEncontrado = contrato.buscarPersonalPorCriterio(criterio.trim());
        }
        return personalEncontrado;
    }

    public OperacionResultado modificarPersonal(Personal personal, int idUsuarioEjecutor)
            throws BaseDatosException {
        OperacionResultado resultado;

        if (!sonDatosModificacionValidos(personal, idUsuarioEjecutor)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_PERSONAL);
        } else if (!esCorreoValido(personal.getCorreo())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CORREO_FORMATO_INVALIDO);
        } else if (!esCupoTutorValido(personal)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CUPO_TUTORADOS_INVALIDO);
        } else {
            String correoNormalizado = personal.getCorreo().trim().toLowerCase();

            if (contrato.existeCorreo(correoNormalizado, personal.getIdUsuario())) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.CORREO_DUPLICADO);
            } else {
                normalizarDatosPersonal(personal, correoNormalizado);

                boolean actualizacionExitosa = contrato.modificarPersonal(
                        personal, idUsuarioEjecutor);

                if (actualizacionExitosa) {
                    resultado = new OperacionResultado(false,
                            ConstantesMensajesSistema.PERSONAL_ACTUALIZADO);
                } else {
                    resultado = new OperacionResultado(true,
                            ConstantesMensajesSistema.ERROR_ACTUALIZAR_PERSONAL);
                }
            }
        }

        return resultado;
    }

    private boolean sonDatosRegistroValidos(Personal personal, int idUsuarioEjecutor) {
        return personal != null
                && Utilidades.esTextoValido(personal.getNombre())
                && Utilidades.esTextoValido(personal.getApellidoPaterno())
                && Utilidades.esTextoValido(personal.getCorreo())
                && personal.getPassword() != null
                && !personal.getPassword().isEmpty()
                && personal.getIdRol() > ID_INVALIDO
                && idUsuarioEjecutor > ID_INVALIDO;
    }

    private boolean sonDatosModificacionValidos(Personal personal, int idUsuarioEjecutor) {
        return personal != null
                && personal.getIdPersonal() > ID_INVALIDO
                && personal.getIdUsuario() > ID_INVALIDO
                && Utilidades.esTextoValido(personal.getNombre())
                && Utilidades.esTextoValido(personal.getApellidoPaterno())
                && Utilidades.esTextoValido(personal.getCorreo())
                && personal.getIdRol() > ID_INVALIDO
                && personal.getIdEstatus() > ID_INVALIDO
                && idUsuarioEjecutor > ID_INVALIDO;
    }

    private boolean esCorreoValido(String correo) {
        return Utilidades.esTextoValido(correo)
                && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    private boolean esContrasenaValida(String password) {
        return password != null
                && PATRON_CONTRASENA_ALFANUMERICA.matcher(password).matches();
    }

    private boolean esCupoTutorValido(Personal personal) {
        boolean cupoValido = true;
        if (personal.getIdRol() == Rol.TUTOR.getIdRol()) {
            int cupo = personal.getCupoTutorados();
            cupoValido = (cupo >= MIN_CUPO_TUTORADOS && cupo <= MAX_CUPO_TUTORADOS);
        }
        return cupoValido;
    }

    private void normalizarDatosPersonal(Personal personal, String correoNormalizado) {
        personal.setNombre(personal.getNombre().trim());
        personal.setApellidoPaterno(personal.getApellidoPaterno().trim());
        String apellidoMaterno = personal.getApellidoMaterno();
        personal.setApellidoMaterno(
                Utilidades.esTextoValido(apellidoMaterno) ? apellidoMaterno.trim() : null);
        personal.setCorreo(correoNormalizado);

        if (personal.getIdRol() != Rol.TUTOR.getIdRol()) {
            personal.setCupoTutorados(SIN_CUPO_TUTORADOS);
        }
    }
    
    public List<Personal> obtenerTodoElPersonal() throws BaseDatosException {
        return contrato.obtenerTodoElPersonal();
    }
    
    public List<Personal> obtenerTutoresDisponibles() throws BaseDatosException {
        return contrato.obtenerTutoresDisponibles();
    }
}
