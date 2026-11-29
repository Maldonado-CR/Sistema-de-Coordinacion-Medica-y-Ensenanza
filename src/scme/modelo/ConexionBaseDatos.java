/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author cinth
 */
public class ConexionBaseDatos {
    
    private static final Logger LOGGER = Logger.getLogger(ConexionBaseDatos.class.getName());
    private static final String ARCHIVO_PROPERTIES = "configbd.properties";
    
    private static String url;
    private static String usuario;
    private static String contrasena;
    private static boolean configuracionCargada = false;
    
    private ConexionBaseDatos() {}
    
    public static Connection obtenerConexionBaseDatos() throws SQLException {
        if (!configuracionCargada) {
            cargarPropiedades();
        }
        
        Connection conexion = DriverManager.getConnection(url, usuario, contrasena);
        LOGGER.log(Level.FINE, "Conexión a base de datos establecida correctamente.");
        return conexion;
    }
    
    private static void cargarPropiedades() throws SQLException {
        Properties propiedades = new Properties();
        try (InputStream flujoEntrada = ConexionBaseDatos.class.getClassLoader().getResourceAsStream(ARCHIVO_PROPERTIES)) {
            
            if (flujoEntrada == null) {
                String mensaje = "No se encontró el archivo de configuración:" + ARCHIVO_PROPERTIES;
                LOGGER.log(Level.SEVERE, mensaje);
                throw new SQLException(mensaje);
            }
            
            propiedades.load(flujoEntrada);
            url = propiedades.getProperty("basedatos.url");
            usuario = propiedades.getProperty("basedatos.usuario");
            contrasena = propiedades.getProperty("basedatos.contrasena");
            configuracionCargada = true;
        } catch (IOException ex) {
            String mensaje = "Error al leer el archivo de configuración: " + ARCHIVO_PROPERTIES;
            LOGGER.log(Level.SEVERE, mensaje, ex);
            throw new SQLException(mensaje, ex);
        }
    }
}
