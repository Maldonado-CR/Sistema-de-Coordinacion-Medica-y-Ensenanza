/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package scme.dominio.contrato;

import java.util.List;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.Rol;
import scme.dominio.pojo.UsuarioEstatus;

/**
 *
 * @author cinth
 */
public interface IPersonalRepositorio {
    /**
     * Obtiene el catálogo de roles aplicables a cuentas de personal.
     */
    public List<Rol> obtenerRolesPersonal();

    /**
     * Obtiene el catálogo de estados operativos de cuenta de usuario.
     */
    public List<UsuarioEstatus> obtenerEstatusUsuario();

    /**
     * Verifica si un correo electrónico ya está registrado en otro usuario.
     */
    public boolean existeCorreo(String correo, int idUsuarioExcluir);

    /**
     * Registra un nuevo miembro del personal y su cuenta de usuario en la base de datos.
     */
    public boolean registrarPersonal(Personal personal, int idUsuarioEjecutor);

    /**
     * Busca un miembro del personal por coincidencia de nombre o correo electrónico.
     */
    public Personal buscarPersonalPorCriterio(String criterio);

    /**
     * Actualiza los datos personales, rol y estatus de un miembro del personal.
     */
    public boolean modificarPersonal(Personal personal, int idUsuarioEjecutor);
}
