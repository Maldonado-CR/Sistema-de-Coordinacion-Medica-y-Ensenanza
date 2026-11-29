/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.Usuario;

/**
 *
 * @author cinth
 */
public interface IRecuperacionRepositorio {
    
    Usuario obtenerUsuarioPorCorreo(String correo) throws RuntimeException;
    
    boolean actualizarPassword(int idUsuario, String nuevaPasswordCifrada) throws RuntimeException;
}
