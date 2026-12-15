/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.excepciones.BaseDatosException;

/**
 *
 * @author cinth
 */
public interface IPersonalRepositorio {
    /**
     * Obtiene el catálogo de roles aplicables a cuentas de personal.
     */
    public List<Rol> obtenerRolesPersonal() throws BaseDatosException;

    /**
     * Obtiene el catálogo de estados operativos de cuenta de usuario.
     */
    public List<EstatusUsuarioEnum> obtenerEstatusUsuario()throws BaseDatosException;

    /**
     * Verifica si un correo electrónico ya está registrado en otro usuario.
     */
    public boolean existeCorreo(String correo, int idUsuarioExcluir)throws BaseDatosException;

    /**
     * Registra un nuevo miembro del personal y su cuenta de usuario en la base de datos.
     */
    public boolean registrarPersonal(Personal personal, int idUsuarioEjecutor)throws BaseDatosException;

    /**
     * Busca un miembro del personal por coincidencia de nombre o correo electrónico.
     */
    public Personal buscarPersonalPorCriterio(String criterio)throws BaseDatosException;

    /**
     * Actualiza los datos personales, rol y estatus de un miembro del personal.
     */
    public boolean modificarPersonal(Personal personal, int idUsuarioEjecutor)throws BaseDatosException;
    
    public List<Personal> obtenerTodoElPersonal() throws BaseDatosException;
    
    public List<Personal> obtenerTutoresDisponibles() throws BaseDatosException;
}
