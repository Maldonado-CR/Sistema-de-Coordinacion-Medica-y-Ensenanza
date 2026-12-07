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
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class AutenticacionDM {

    private static final int CREDENCIALES_INCORRECTAS = -1;

    private final IAutenticacionRepositorio contrato;

    public AutenticacionDM(IAutenticacionRepositorio contrato) {
        this.contrato = contrato;
    }

    public Autenticacion verificarCredencialesUsuario(String correo, String password)
            throws BaseDatosException {
        Autenticacion respuesta = new Autenticacion();

        if (correo == null || correo.trim().isEmpty() || password == null || password.isEmpty()) {
            respuesta.setCredencialesCorrectas(false);
            respuesta.setMensaje(ConstantesMensajesSistema.CAMPOS_VACIOS_LOGIN);
        } else {
            String passwordCifrado = Utilidades.generarCifradoSHA256(password);
            int idUsuario = contrato.verificarCredenciales(correo.trim(), passwordCifrado);

            if (idUsuario == CREDENCIALES_INCORRECTAS) {
                respuesta.setCredencialesCorrectas(false);
                respuesta.setMensaje(ConstantesMensajesSistema.CREDENCIALES_INCORRECTAS);
            } else {
                EstatusUsuarioEnum estatus = contrato.verificarEstatusUsuario(idUsuario);
                respuesta.setCredencialesCorrectas(true);

                if (estatus == EstatusUsuarioEnum.ACTIVO) {
                    respuesta.setActivo(true);
                    Usuario infoUsuario = contrato.obtenerInformacionUsuario(idUsuario);
                    respuesta.setUsuario(infoUsuario);
                    respuesta.setMensaje(String.format(
                            ConstantesMensajesSistema.BIENVENIDA_USUARIO,
                            infoUsuario.getNombre()));
                } else {
                    respuesta.setActivo(false);
                    if (estatus == EstatusUsuarioEnum.BLOQUEADO) {
                        respuesta.setMensaje(ConstantesMensajesSistema.CUENTA_BLOQUEADA);
                    } else if (estatus == EstatusUsuarioEnum.INACTIVO) {
                        respuesta.setMensaje(ConstantesMensajesSistema.CUENTA_INACTIVA);
                    } else {
                        respuesta.setMensaje(ConstantesMensajesSistema.ESTADO_CUENTA_INVALIDO);
                    }
                }
            }
        }

        return respuesta;
    }
}