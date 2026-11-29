/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

/**
 *
 * @author cinth
 */
public class Autenticacion {
    private boolean credencialesCorrectas;
    private String mensaje;
    private boolean activo;
    private Usuario usuario;

    public Autenticacion() {
    }

    public boolean isCredencialesCorrectas() {
        return credencialesCorrectas;
    }

    public void setCredencialesCorrectas(boolean credencialesCorrectas) {
        this.credencialesCorrectas = credencialesCorrectas;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}