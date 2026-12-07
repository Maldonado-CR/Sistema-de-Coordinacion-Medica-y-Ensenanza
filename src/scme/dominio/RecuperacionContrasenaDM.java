/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import nutricionalappfx.utilidades.Utilidades;
import scme.dominio.contrato.IRecuperacionRepositorio;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.excepciones.BaseDatosException;
import scme.modelo.servicio.ServicioCorreo;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class RecuperacionContrasenaDM {

    private static final int ID_USUARIO_NO_ASIGNADO = -1;
    private static final int MINUTOS_VIGENCIA_CODIGO = 15;
    private static final int LONGITUD_MINIMA_PASSWORD = 8;
    private static final int LIMITE_CODIGO_SEIS_DIGITOS = 1000000;
    private static final String FORMATO_CODIGO_SEIS_DIGITOS = "%06d";

    private final IRecuperacionRepositorio contrato;
    private int idUsuarioObjetivo = ID_USUARIO_NO_ASIGNADO;
    private String codigoGenerado;
    private LocalDateTime expiracionCodigo;

    public RecuperacionContrasenaDM(IRecuperacionRepositorio contrato) {
        this.contrato = contrato;
    }

    public OperacionResultado solicitarCodigoRecuperacion(String correo)
            throws BaseDatosException {
        OperacionResultado resultado;

        if (correo == null || correo.trim().isEmpty()) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CORREO_OBLIGATORIO_RECUPERACION);
        } else {
            Usuario usuario = contrato.obtenerUsuarioPorCorreo(correo.trim());
            if (usuario == null) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.CUENTA_NO_ENCONTRADA_CORREO);
            } else if (usuario.getIdEstatus() == EstatusUsuarioEnum.INACTIVO.getIdEstatus()) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.CUENTA_DESACTIVADA_RECUPERACION);
            } else {
                String codigo = generarCodigoSeisDigitos();
                boolean enviado = ServicioCorreo.enviarCorreoRecuperacion(
                        usuario.getCorreo(), codigo);

                if (!enviado) {
                    resultado = new OperacionResultado(true,
                            ConstantesMensajesSistema.ERROR_ENVIO_CORREO_VERIFICACION);
                } else {
                    this.idUsuarioObjetivo = usuario.getIdUsuario();
                    this.codigoGenerado = codigo;
                    this.expiracionCodigo = LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA_CODIGO);
                    resultado = new OperacionResultado(false, String.format(
                            ConstantesMensajesSistema.CODIGO_VERIFICACION_ENVIADO,
                            usuario.getCorreo(), MINUTOS_VIGENCIA_CODIGO));
                }
            }
        }

        return resultado;
    }
    public OperacionResultado restablecerPassword(String codigoIngresado,
            String nuevaPassword, String confirmarPassword) throws BaseDatosException {
        OperacionResultado resultado;

        if (codigoGenerado == null || idUsuarioObjetivo == ID_USUARIO_NO_ASIGNADO) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.SOLICITAR_CODIGO_PRIMERO);
        } else if (codigoIngresado == null || codigoIngresado.trim().isEmpty()
                || nuevaPassword == null || nuevaPassword.isEmpty()
                || confirmarPassword == null || confirmarPassword.isEmpty()) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CAMPOS_VACIOS_RESTABLECER);
        } else if (LocalDateTime.now().isAfter(expiracionCodigo)) {
            limpiarEstadoTemporal();
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CODIGO_VERIFICACION_EXPIRADO);
        } else if (!codigoGenerado.equals(codigoIngresado.trim())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CODIGO_VERIFICACION_INCORRECTO);
        } else if (nuevaPassword.length() < LONGITUD_MINIMA_PASSWORD) {
            resultado = new OperacionResultado(true, String.format(
                    ConstantesMensajesSistema.LONGITUD_MINIMA_CONTRASENA_INVALIDA,
                    LONGITUD_MINIMA_PASSWORD));
        } else if (!nuevaPassword.equals(confirmarPassword)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CONTRASENAS_NO_COINCIDEN);
        } else {
            String passwordCifrada = Utilidades.generarCifradoSHA256(nuevaPassword);
            boolean actualizado = contrato.actualizarPassword(idUsuarioObjetivo, passwordCifrada);

            if (!actualizado) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.ERROR_ACTUALIZAR_CONTRASENA);
            } else {
                limpiarEstadoTemporal();
                resultado = new OperacionResultado(false,
                        ConstantesMensajesSistema.CONTRASENA_RESTABLECIDA_EXITO);
            }
        }

        return resultado;
    }

    private String generarCodigoSeisDigitos() {
        SecureRandom aleatorio = new SecureRandom();
        int numero = aleatorio.nextInt(LIMITE_CODIGO_SEIS_DIGITOS);
        return String.format(FORMATO_CODIGO_SEIS_DIGITOS, numero);
    }

    private void limpiarEstadoTemporal() {
        this.idUsuarioObjetivo = ID_USUARIO_NO_ASIGNADO;
        this.codigoGenerado = null;
        this.expiracionCodigo = null;
    }
}