/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.UsuarioEstatus;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface IAutenticacionRepositorio {
    
    int verificarCredenciales(String identificador, String password) throws BaseDatosException;

    EstatusUsuarioEnum verificarEstatusUsuario(int idUsuario) throws BaseDatosException;

    Usuario obtenerInformacionUsuario(int idUsuario) throws BaseDatosException;
    
}
