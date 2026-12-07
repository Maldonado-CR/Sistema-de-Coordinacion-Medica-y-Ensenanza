/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package scme.dominio.pojo.enumeraciones;

/**
 *
 * @author cinth
 */
public enum Rol {
    ESTUDIANTE(1, "Estudiante"),
    PERSONAL_ADMINISTRATIVO(2, "Personal Administrativo"),
    COORDINADORA(3, "Coordinadora"),
    TUTOR(4, "Tutor");

    private final int idRol;
    private final String nombre;

    Rol(int idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }

    public int getIdRol() {
        return idRol;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
