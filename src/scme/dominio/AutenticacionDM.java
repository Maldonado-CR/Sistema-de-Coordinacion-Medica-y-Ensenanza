/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import nutricionalappfx.utilidades.Utilidades;
import scme.dominio.contrato.IAutenticacionRepositorio;
import scme.dominio.pojo.Autenticacion;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.UsuarioEstatus;

/**
 *
 * @author cinth
 */
public class AutenticacionDM {

    private final IAutenticacionRepositorio contrato;
    private static final int CREDENCIALES_INCORRECTAS = -1;
    private static final int ESTATUS_USUARIO_ACTIVO = 1;
    private static final int ESTATUS_USUARIO_BLOQUEADO = 2;
    private static final int ESTATUS_USUARIO_INACTIVO = 3;

    public AutenticacionDM(IAutenticacionRepositorio contrato) {
        this.contrato = contrato;
    }

    public Autenticacion verificarCredencialesUsuario(String correo, String password) throws RuntimeException {
        Autenticacion respuesta = new Autenticacion();

        if (correo == null || correo.trim().isEmpty() || password == null || password.isEmpty()) {
            respuesta.setCredencialesCorrectas(false);
            respuesta.setMensaje("Los campos están vacíos.");
            return respuesta;
        }

        String passwordCifrado = Utilidades.generarCifradoSHA256(password);
        int idUsuario = contrato.verificarCredenciales(correo, passwordCifrado);

        if (idUsuario == CREDENCIALES_INCORRECTAS) {
            respuesta.setCredencialesCorrectas(false);
            respuesta.setMensaje("Correo electrónico y/o contraseña incorrectos.\nFavor de verificar la información.");
            return respuesta;
        }

        UsuarioEstatus estatus = contrato.verificarEstatusUsuario(idUsuario);

        if (estatus.getIdEstatus() == ESTATUS_USUARIO_ACTIVO) {
            respuesta.setCredencialesCorrectas(true);
            respuesta.setActivo(true);
            Usuario infoUsuario = contrato.obtenerInformacionUsuario(idUsuario);
            respuesta.setUsuario(infoUsuario);
            respuesta.setMensaje("Bienvenido(a) " + infoUsuario.getNombre()
                    + " al Sistema de Coordinación Médica y Enseñanza.");
            return respuesta;
        }

        respuesta.setCredencialesCorrectas(true);
        respuesta.setActivo(false);

        if (estatus.getIdEstatus() == ESTATUS_USUARIO_BLOQUEADO) {
            respuesta.setMensaje("Tu cuenta se encuentra bloqueada por seguridad.\n"
                    + "Contacta a la Coordinación Académica o restablece tu contraseña.");
        } else if (estatus.getIdEstatus() == ESTATUS_USUARIO_INACTIVO) {
            respuesta.setMensaje("Lo sentimos, tu cuenta ha sido desactivada.\n"
                    + "Acude a la Unidad Médica de Enseñanza para más información.");
        } else {
            respuesta.setMensaje("Estado de cuenta no válido. Contacta al administrador.");
        }

        return respuesta;
    }
}