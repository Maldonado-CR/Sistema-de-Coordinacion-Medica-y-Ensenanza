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
import scme.SCME;
import scme.dominio.AutenticacionDM;
import scme.dominio.pojo.Autenticacion;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.dao.AutenticacionDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLIniciarSesionController implements Initializable {
    
    private static final Logger BITACORA = Logger.getLogger(
            FXMLIniciarSesionController.class.getName());

    private static final String CADENA_VACIA = "";
    private static final String ESTILO_TEXTO_ERROR = "-fx-text-fill: #DC2626;";

    private static final String RUTA_MENU_ESTUDIANTE = "vista/FXMLMenuEstudiante.fxml";
    private static final String TITULO_MENU_ESTUDIANTE = "SCME - Menú Estudiante";
    private static final String RUTA_MENU_ADMINISTRADOR = "vista/FXMLMenuAdministrador.fxml";
    private static final String TITULO_MENU_ADMINISTRADOR = "SCME - Menú Administrador";
    private static final String RUTA_MENU_COORDINADOR = "vista/FXMLMenuCoordinador.fxml";
    private static final String TITULO_MENU_COORDINADOR = "SCME - Menú Coordinador";
    private static final String RUTA_MENU_TUTOR = "vista/FXMLMenuTutor.fxml";
    private static final String TITULO_MENU_TUTOR = "SCME - Menú Tutor";
    private static final String RUTA_RECUPERAR_CONTRASENA = "vista/FXMLRecuperarContrasena.fxml";
    private static final String TITULO_RECUPERAR_CONTRASENA = "SCME - Recuperar Contraseña";

    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtContrasenia;
    @FXML
    private Label lblErrorLogin;

    private AutenticacionDM autenticacionDM;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        autenticacionDM = new AutenticacionDM(new AutenticacionDAO());
        lblErrorLogin.setText(CADENA_VACIA);
        lblErrorLogin.setVisible(false);
    }

    @FXML
    private void handleBotonIngresar(ActionEvent evento) {
        lblErrorLogin.setVisible(false);
        String identificador = txtUsuario.getText().trim();
        String password = txtContrasenia.getText();

        if (validarCampos(identificador, password)) {
            try {
                Autenticacion respuesta = autenticacionDM.verificarCredencialesUsuario(
                        identificador, password);

                if (!respuesta.isCredencialesCorrectas()) {
                    mostrarErrorEnVista(respuesta.getMensaje());
                    txtContrasenia.clear();
                } else if (!respuesta.isActivo()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_ACCESO_RESTRINGIDO,
                            respuesta.getMensaje(),
                            Alert.AlertType.WARNING);
                    txtContrasenia.clear();
                } else {
                    redirigirPorRol(respuesta.getUsuario());
                }
            } catch (BaseDatosException excepcion) {
                BITACORA.log(Level.SEVERE,
                        "Error de conexión durante el inicio de sesión.", excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    private boolean validarCampos(String identificador, String password) {
        boolean camposValidos = true;
        if (identificador.isEmpty() || password.isEmpty()) {
            mostrarErrorEnVista(ConstantesMensajesSistema.INGRESAR_CREDENCIALES_LOGIN);
            camposValidos = false;
        }
        return camposValidos;
    }

    private void mostrarErrorEnVista(String mensaje) {
        lblErrorLogin.setText(mensaje);
        lblErrorLogin.setStyle(ESTILO_TEXTO_ERROR);
        lblErrorLogin.setVisible(true);
    }

    private void redirigirPorRol(Usuario usuario) {
        Rol rolUsuario = Rol.obtenerPorId(usuario.getIdRol());

        if (rolUsuario == null) {
            BITACORA.log(Level.WARNING, "Rol no reconocido: {0}", usuario.getIdRol());
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_ROL,
                    ConstantesMensajesSistema.ROL_USUARIO_NO_VALIDO,
                    Alert.AlertType.ERROR);
        } else {
            String rutaVista = CADENA_VACIA;
            String tituloVentana = CADENA_VACIA;

            switch (rolUsuario) {
                case ESTUDIANTE:
                    rutaVista = RUTA_MENU_ESTUDIANTE;
                    tituloVentana = TITULO_MENU_ESTUDIANTE;
                    break;
                case ADMINISTRADOR:
                    rutaVista = RUTA_MENU_ADMINISTRADOR;
                    tituloVentana = TITULO_MENU_ADMINISTRADOR;
                    break;
                case COORDINADORA:
                    rutaVista = RUTA_MENU_COORDINADOR;
                    tituloVentana = TITULO_MENU_COORDINADOR;
                    break;
                case TUTOR:
                    rutaVista = RUTA_MENU_TUTOR;
                    tituloVentana = TITULO_MENU_TUTOR;
                    break;
                default:
                    break;
            }

            cambiarPantalla(rutaVista, tituloVentana,
                    ConstantesMensajesSistema.ERROR_ABRIR_PANTALLA_PRINCIPAL, usuario);
        }
    }

    @FXML
    private void handleOlvideContrasena(ActionEvent evento) {
        cambiarPantalla(RUTA_RECUPERAR_CONTRASENA, TITULO_RECUPERAR_CONTRASENA,
                ConstantesMensajesSistema.ERROR_ABRIR_RECUPERACION, null);
    }

    private void cambiarPantalla(String rutaVista, String tituloVentana,
            String mensajeError, Usuario usuario) {
        try {
            Stage escenario = (Stage) txtUsuario.getScene().getWindow();
            FXMLLoader cargador = new FXMLLoader(SCME.class.getResource(rutaVista));
            Parent vista = cargador.load();

            if (usuario != null) {
                Object controlador = cargador.getController();
                if (controlador instanceof FXMLMenuEstudianteController) {
                    ((FXMLMenuEstudianteController) controlador).inicializarUsuario(usuario);
                }
            }

            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle(tituloVentana);
            escenario.centerOnScreen();
            escenario.show();
        } catch (IOException excepcion) {
            BITACORA.log(Level.SEVERE, "No se pudo cargar la vista: " + rutaVista, excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_NAVEGACION,
                    mensajeError,
                    Alert.AlertType.ERROR);
        }
    }
}
