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
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import nutricionalappfx.utilidades.Utilidades;
import scme.SCME;
import scme.dominio.RecuperacionContrasenaDM;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.dao.RecuperacionContraseniaDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLRecuperarContrasenaController implements Initializable {
    
    private static final Logger BITACORA = Logger.getLogger(
            FXMLRecuperarContrasenaController.class.getName());

    private static final String CADENA_VACIA = "";
    private static final String COLOR_INFO_HEX = "#2563EB";
    private static final String COLOR_ERROR_HEX = "#DC2626";
    private static final String COLOR_EXITO_HEX = "#16A34A";
    private static final String PREFIJO_ESTILO_TEXTO = "-fx-text-fill: ";
    private static final String SUFIJO_ESTILO_TEXTO = ";";

    private static final String RUTA_INICIO_SESION = "vista/FXMLIniciarSesion.fxml";
    private static final String TITULO_INICIO_SESION = "SCME - Iniciar Sesión";

    @FXML
    private TextField tfCorreo;
    @FXML
    private Button btnEnviarCodigo;
    @FXML
    private VBox vbPasoRestablecer;
    @FXML
    private TextField tfCodigo;
    @FXML
    private PasswordField pfNuevaPassword;
    @FXML
    private PasswordField pfConfirmarPassword;
    @FXML
    private Label lbMensaje;

    private RecuperacionContrasenaDM recuperacionDM;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        recuperacionDM = new RecuperacionContrasenaDM(new RecuperacionContraseniaDAO());
        lbMensaje.setText(CADENA_VACIA);
    }

    @FXML
    private void handleBotonEnviarCodigo(ActionEvent evento) {
        String correo = tfCorreo.getText().trim();

        btnEnviarCodigo.setDisable(true);
        mostrarMensaje(ConstantesMensajesSistema.VERIFICANDO_Y_ENVIANDO_CODIGO, COLOR_INFO_HEX);

        Task<OperacionResultado> tareaEnvio = new Task<OperacionResultado>() {
            @Override
            protected OperacionResultado call() throws BaseDatosException {
                return recuperacionDM.solicitarCodigoRecuperacion(correo);
            }
        };

        tareaEnvio.setOnSucceeded(eventoExito -> {
            btnEnviarCodigo.setDisable(false);
            OperacionResultado resultado = tareaEnvio.getValue();

            if (resultado.isError()) {
                mostrarMensaje(resultado.getMensaje(), COLOR_ERROR_HEX);
            } else {
                mostrarMensaje(resultado.getMensaje(), COLOR_EXITO_HEX);
                vbPasoRestablecer.setDisable(false);
                tfCodigo.requestFocus();
            }
        });

        tareaEnvio.setOnFailed(eventoFallo -> {
            btnEnviarCodigo.setDisable(false);
            Throwable error = tareaEnvio.getException();
            BITACORA.log(Level.SEVERE, "Error al procesar solicitud de recuperación.", error);
            String mensajeError = (error != null && error.getMessage() != null)
                    ? error.getMessage()
                    : ConstantesMensajesSistema.ERROR_INESPERADO_SERVIDOR;
            mostrarMensaje(mensajeError, COLOR_ERROR_HEX);
        });

        Thread hiloEnvio = new Thread(tareaEnvio);
        hiloEnvio.setDaemon(true);
        hiloEnvio.start();
    }

    @FXML
    private void handleBotonRestablecer(ActionEvent evento) {
        String codigo = tfCodigo.getText();
        String nuevaPassword = pfNuevaPassword.getText();
        String confirmarPassword = pfConfirmarPassword.getText();

        try {
            OperacionResultado resultado = recuperacionDM.restablecerPassword(
                    codigo, nuevaPassword, confirmarPassword);

            if (resultado.isError()) {
                mostrarMensaje(resultado.getMensaje(), COLOR_ERROR_HEX);
            } else {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_CONTRASENA_ACTUALIZADA,
                        resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                volverAInicioSesion();
            }
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE, "Error al restablecer la contraseña.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleVolverInicioSesion(ActionEvent evento) {
        volverAInicioSesion();
    }

    private void volverAInicioSesion() {
        try {
            Stage escenario = (Stage) tfCorreo.getScene().getWindow();
            FXMLLoader cargador = new FXMLLoader(SCME.class.getResource(RUTA_INICIO_SESION));
            Parent vista = cargador.load();

            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle(TITULO_INICIO_SESION);
            escenario.centerOnScreen();
            escenario.show();
        } catch (IOException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "No se pudo regresar a la vista de inicio de sesión.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_NAVEGACION,
                    ConstantesMensajesSistema.ERROR_CARGAR_INICIO_SESION,
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarMensaje(String texto, String colorHex) {
        lbMensaje.setText(texto);
        lbMensaje.setStyle(PREFIJO_ESTILO_TEXTO + colorHex + SUFIJO_ESTILO_TEXTO);
    }
}
