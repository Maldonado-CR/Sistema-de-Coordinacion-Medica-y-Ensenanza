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

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLRecuperarContrasenaController implements Initializable {
    
    private static final Logger BITACORA = Logger.getLogger(FXMLRecuperarContrasenaController.class.getName());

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
        lbMensaje.setText("");
    }

    @FXML
    private void handleBotonEnviarCodigo(ActionEvent event) {
        String correo = tfCorreo.getText().trim();

        btnEnviarCodigo.setDisable(true);
        mostrarMensaje("Verificando cuenta y enviando código...", "#2563EB");

        Task<OperacionResultado> tareaEnvio = new Task<OperacionResultado>() {
            @Override
            protected OperacionResultado call() {
                return recuperacionDM.solicitarCodigoRecuperacion(correo);
            }
        };

        tareaEnvio.setOnSucceeded(e -> {
            btnEnviarCodigo.setDisable(false);
            OperacionResultado resultado = tareaEnvio.getValue();

            if (resultado.isError()) {
                mostrarMensaje(resultado.getMensaje(), "#DC2626");
            } else {
                mostrarMensaje(resultado.getMensaje(), "#16A34A");
                vbPasoRestablecer.setDisable(false);
                tfCodigo.requestFocus();
            }
        });

        tareaEnvio.setOnFailed(e -> {
            btnEnviarCodigo.setDisable(false);
            Throwable error = tareaEnvio.getException();
            BITACORA.log(Level.SEVERE, "Error al procesar solicitud de recuperación.", error);
            mostrarMensaje(error != null ? error.getMessage() : "Error inesperado en el servidor.", "#DC2626");
        });

        Thread hiloEnvio = new Thread(tareaEnvio);
        hiloEnvio.setDaemon(true);
        hiloEnvio.start();
    }

    @FXML
    private void handleBotonRestablecer(ActionEvent event) {
        String codigo = tfCodigo.getText();
        String nuevaPassword = pfNuevaPassword.getText();
        String confirmarPassword = pfConfirmarPassword.getText();

        try {
            OperacionResultado resultado = recuperacionDM.restablecerPassword(
                    codigo, nuevaPassword, confirmarPassword);

            if (resultado.isError()) {
                mostrarMensaje(resultado.getMensaje(), "#DC2626");
                return;
            }

            Utilidades.mostrarAlertaSimple("Contraseña Actualizada",
                    resultado.getMensaje(), Alert.AlertType.INFORMATION);
            volverAInicioSesion();

        } catch (RuntimeException e) {
            BITACORA.log(Level.SEVERE, "Error al restablecer la contraseña.", e);
            Utilidades.mostrarAlertaSimple("Error de Servidor",
                    e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleVolverInicioSesion(ActionEvent event) {
        volverAInicioSesion();
    }

    private void volverAInicioSesion() {
        try {
            Stage escenario = (Stage) tfCorreo.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SCME.class.getResource("vista/FXMLIniciarSesion.fxml"));
            Parent vista = loader.load();

            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle("SCME - Iniciar Sesión");
            escenario.centerOnScreen();
            escenario.show();
        } catch (IOException e) {
            BITACORA.log(Level.SEVERE, "No se pudo regresar a la vista de inicio de sesión.", e);
            Utilidades.mostrarAlertaSimple("Error de Navegación",
                    "No se pudo cargar la pantalla de inicio de sesión.", Alert.AlertType.ERROR);
        }
    }

    private void mostrarMensaje(String texto, String colorHex) {
        lbMensaje.setText(texto);
        lbMensaje.setStyle("-fx-text-fill: " + colorHex + ";");
    }
  
    
}
