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
import scme.modelo.servicio.ServicioCorreo;

/**
 *
 * @author cinth
 */
public class RecuperacionContrasenaDM {

    private static final int ESTATUS_USUARIO_INACTIVO = 3;
    private static final int MINUTOS_VIGENCIA_CODIGO = 15;
    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final IRecuperacionRepositorio contrato;
    private int idUsuarioObjetivo = -1;
    private String codigoGenerado;
    private LocalDateTime expiracionCodigo;

    public RecuperacionContrasenaDM(IRecuperacionRepositorio contrato) {
        this.contrato = contrato;
    }

    public OperacionResultado solicitarCodigoRecuperacion(String correo) throws RuntimeException {
        if (correo == null || correo.trim().isEmpty()) {
            return new OperacionResultado(true, "Ingresa tu correo electrónico institucional.");
        }

        Usuario usuario = contrato.obtenerUsuarioPorCorreo(correo.trim());
        if (usuario == null) {
            return new OperacionResultado(true, "No existe ninguna cuenta asociada a ese correo electrónico.");
        }

        if (usuario.getIdEstatus() == ESTATUS_USUARIO_INACTIVO) {
            return new OperacionResultado(true,
                    "La cuenta se encuentra desactivada. Acude a la Coordinación Académica.");
        }

        String codigo = generarCodigoSeisDigitos();
        boolean enviado = ServicioCorreo.enviarCorreoRecuperacion(usuario.getCorreo(), codigo);

        if (!enviado) {
            return new OperacionResultado(true,
                    "No se pudo enviar el correo de verificación. Verifica tu conexión e inténtalo de nuevo.");
        }

        this.idUsuarioObjetivo = usuario.getIdUsuario();
        this.codigoGenerado = codigo;
        this.expiracionCodigo = LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA_CODIGO);

        return new OperacionResultado(false,
                "Código enviado a " + usuario.getCorreo() + ". Tienes 15 minutos para utilizarlo.");
    }

    public OperacionResultado restablecerPassword(String codigoIngresado,
            String nuevaPassword, String confirmarPassword) throws RuntimeException {

        if (codigoGenerado == null || idUsuarioObjetivo == -1) {
            return new OperacionResultado(true, "Primero debes solicitar un código de verificación.");
        }

        if (codigoIngresado == null || codigoIngresado.trim().isEmpty()
                || nuevaPassword == null || nuevaPassword.isEmpty()
                || confirmarPassword == null || confirmarPassword.isEmpty()) {
            return new OperacionResultado(true, "Completa todos los campos para restablecer tu contraseña.");
        }

        if (LocalDateTime.now().isAfter(expiracionCodigo)) {
            limpiarEstadoTemporal();
            return new OperacionResultado(true,
                    "El código de verificación ha expirado. Solicita uno nuevo.");
        }

        if (!codigoGenerado.equals(codigoIngresado.trim())) {
            return new OperacionResultado(true, "El código de verificación ingresado es incorrecto.");
        }

        if (nuevaPassword.length() < LONGITUD_MINIMA_PASSWORD) {
            return new OperacionResultado(true,
                    "La nueva contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres.");
        }

        if (!nuevaPassword.equals(confirmarPassword)) {
            return new OperacionResultado(true, "Las contraseñas no coinciden.");
        }

        String passwordCifrada = Utilidades.generarCifradoSHA256(nuevaPassword);
        boolean actualizado = contrato.actualizarPassword(idUsuarioObjetivo, passwordCifrada);

        if (!actualizado) {
            return new OperacionResultado(true, "No se pudo actualizar la contraseña en la base de datos.");
        }

        limpiarEstadoTemporal();
        return new OperacionResultado(false,
                "Tu contraseña ha sido actualizada correctamente. Ya puedes iniciar sesión.");
    }

    private String generarCodigoSeisDigitos() {
        SecureRandom aleatorio = new SecureRandom();
        int numero = aleatorio.nextInt(1000000);
        return String.format("%06d", numero);
    }

    private void limpiarEstadoTemporal() {
        this.idUsuarioObjetivo = -1;
        this.codigoGenerado = null;
        this.expiracionCodigo = null;
    }
}