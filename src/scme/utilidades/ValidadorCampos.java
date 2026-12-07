/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.utilidades;

import java.util.regex.Pattern;

/**
 *
 * @author Maria Jose
 */
public final class ValidadorCampos {
    
    private static final Pattern PATRON_CORREO = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_CONTRASENA_ALFANUMERICA = Pattern.compile("^[A-Za-z0-9]{12}$");
    private static final Pattern PATRON_MATRICULA = Pattern.compile("^S\\d{8}$");
    private static final Pattern PATRON_NUMERO_PERSONAL = Pattern.compile("^[A-Za-z0-9-]{4,20}$");
    
    private ValidadorCampos() {}
    
    public static boolean esCorreoValido(String correo) {
        return Utilidades.esTextoValido(correo) && PATRON_CORREO.matcher(
                correo.trim()).matches();
    }
    
    public static boolean esContrasenaValida(String password) {
        return password != null && PATRON_CONTRASENA_ALFANUMERICA.matcher(password).matches();
    }
    
    public static boolean esMatriculaValida(String matricula) {
        return Utilidades.esTextoValido(matricula) && PATRON_MATRICULA.matcher(
                matricula.trim()).matches();
    }
    
    public static boolean esNumeroPersonalValido(String numeroPersonal) {
        return Utilidades.esTextoValido(numeroPersonal) && PATRON_NUMERO_PERSONAL.matcher(
                numeroPersonal.trim()).matches();
    }
    
}
