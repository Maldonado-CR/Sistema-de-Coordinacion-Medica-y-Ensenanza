/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.UsuarioEstatus;

/**
 *
 * @author cinth
 */
public interface IAutenticacionRepositorio {
    
    public int verificarCredenciales(String noPersonal, String contrasenia) 
            throws RuntimeException;
    
    public UsuarioEstatus verificarEstatusUsuario(int idColaborador) 
            throws RuntimeException;
    
    public Usuario obtenerInformacionUsuario(int idColaborador)
            throws RuntimeException;
    
}
