/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.Usuario;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface IRecuperacionRepositorio {
    
    /**
     * Busca la información básica de un usuario a partir de su correo electrónico.
     */
    public Usuario obtenerUsuarioPorCorreo(String correo) throws BaseDatosException;

    /**
     * Actualiza la contraseña cifrada del usuario, reinicia intentos fallidos y reactiva la cuenta.
     */
    public boolean actualizarPassword(int idUsuario, String nuevaPasswordCifrada)
            throws BaseDatosException;
}
