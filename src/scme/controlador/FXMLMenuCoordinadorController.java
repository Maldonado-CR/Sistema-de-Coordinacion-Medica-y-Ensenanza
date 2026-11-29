/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import scme.SCME;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLMenuCoordinadorController implements Initializable {

    @FXML
    private VBox vbContenido;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void handleCerrarSesion(ActionEvent event) {
        try {
            Stage escenario = (Stage) vbContenido.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(SCME.class.getResource("vista/FXMLIniciarSesion.fxml"));
            Parent vista = loader.load();

            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle("Iniciar Sesión");
            escenario.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
