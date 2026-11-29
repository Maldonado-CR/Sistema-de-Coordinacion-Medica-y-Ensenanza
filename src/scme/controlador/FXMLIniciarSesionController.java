/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import nutricionalappfx.utilidades.Utilidades;
import scme.SCME;
import scme.dominio.AutenticacionDM;
import scme.dominio.pojo.Autenticacion;
import scme.dominio.pojo.Usuario;
import scme.modelo.dao.AutenticacionDAO;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLIniciarSesionController implements Initializable {
    
    private static final Logger BITACORA = Logger.getLogger(FXMLIniciarSesionController.class.getName());

    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtContrasenia;
    @FXML
    private Label lblErrorLogin;

    private static final int ROL_ESTUDIANTE = 1;
    private static final int ROL_ADMINISTRATIVO = 2;
    private static final int ROL_COORDINADORA = 3;
    private static final int ROL_TUTOR = 4;


    private AutenticacionDM autenticacionDM;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        autenticacionDM = new AutenticacionDM(new AutenticacionDAO());
        lblErrorLogin.setText("");
        lblErrorLogin.setVisible(false);
    }

    @FXML
    private void handleBotonIngresar(ActionEvent event) {
        lblErrorLogin.setVisible(false);
        String identificador = txtUsuario.getText().trim();
        String password = txtContrasenia.getText();

        if (!validarCampos(identificador, password)) {
            return;
        }

        try {
            Autenticacion respuesta = autenticacionDM.verificarCredencialesUsuario(identificador, password);

            if (!respuesta.isCredencialesCorrectas()) {
                mostrarErrorEnVista(respuesta.getMensaje());
                txtContrasenia.clear();
                return;
            }

            if (!respuesta.isActivo()) {
                Utilidades.mostrarAlertaSimple("Acceso Restringido",
                        respuesta.getMensaje(), Alert.AlertType.WARNING);
                txtContrasenia.clear();
                return;
            }

            Usuario usuario = respuesta.getUsuario();
            redirigirPorRol(usuario);

        } catch (RuntimeException e) {
            BITACORA.log(Level.SEVERE, "Error de conexión durante el inicio de sesión.", e);
            Utilidades.mostrarAlertaSimple("Error de Servidor",
                    e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private boolean validarCampos(String identificador, String password) {
        if (identificador.isEmpty() || password.isEmpty()) {
            mostrarErrorEnVista("Por favor, ingresa tu matrícula/correo y contraseña.");
            return false;
        }
        return true;
    }

    private void mostrarErrorEnVista(String mensaje) {
        lblErrorLogin.setText(mensaje);
        lblErrorLogin.setStyle("-fx-text-fill: #DC2626;");
        lblErrorLogin.setVisible(true);
    }

    private void redirigirPorRol(Usuario usuario) {
        String rutaVista;
        String tituloVentana;

        switch (usuario.getIdRol()) {
            case ROL_ESTUDIANTE:
                rutaVista = "vista/FXMLMenuEstudiante.fxml";
                tituloVentana = "SCME - Menú Estudiante";
                break;
            case ROL_ADMINISTRATIVO:
                rutaVista = "vista/FXMLMenuAdministrador.fxml";
                tituloVentana = "SCME - Menú Administrador";
                break;
            case ROL_COORDINADORA:
                rutaVista = "vista/FXMLMenuCoordinador.fxml";
                tituloVentana = "SCME - Menú Coordinador";
                break;
            case ROL_TUTOR:
                rutaVista = "vista/FXMLMenuTutor.fxml";
                tituloVentana = "SCME - Menú Tutor";
                break;
            default:
                BITACORA.log(Level.WARNING, "Rol no reconocido: {0}", usuario.getIdRol());
                Utilidades.mostrarAlertaSimple("Error de Rol",
                        "El usuario no tiene un rol válido asignado.", Alert.AlertType.ERROR);
                return;
        }

        try {
            Stage escenario = (Stage) txtUsuario.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SCME.class.getResource(rutaVista));
            Parent vista = loader.load();

            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle(tituloVentana);
            escenario.centerOnScreen();
            escenario.show();
        } catch (IOException e) {
            BITACORA.log(Level.SEVERE, "No se pudo cargar la vista: " + rutaVista, e);
            Utilidades.mostrarAlertaSimple("Error de Navegación",
                    "No se pudo abrir la pantalla principal del sistema.", Alert.AlertType.ERROR);
        }
    }
    @FXML
    private void handleOlvideContrasena(ActionEvent event) {
        try {
            Stage escenario = (Stage) txtUsuario.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SCME.class.getResource("vista/FXMLRecuperarContrasena.fxml"));
            Parent vista = loader.load();

            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle("SCME - Recuperar Contraseña");
            escenario.centerOnScreen();
            escenario.show();
        } catch (IOException e) {
            BITACORA.log(Level.SEVERE, "Error al abrir recuperación de contraseña.", e);
            Utilidades.mostrarAlertaSimple("Error de Navegación",
                    "No se pudo abrir la pantalla de recuperación.", Alert.AlertType.ERROR);
        }
    }
    
}
