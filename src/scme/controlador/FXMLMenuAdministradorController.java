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
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import scme.SCME;
import scme.dominio.pojo.Usuario;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLMenuAdministradorController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(FXMLMenuAdministradorController.class.getName());

    @FXML
    private Label lbUsuarioActivo;

    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }
    
    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
        if (usuario != null && usuario.getCorreo() != null) {
            lbUsuarioActivo.setText("Administrador: " + usuario.getCorreo());
        }
    }

    @FXML
    private void handleBotonRegistrarPersonal(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLRegistrarPersonal.fxml",
                "Registrar Personal (SCME-CU02)");
    }

    @FXML
    private void handleBotonModificarPersonal(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLModificarPersonal.fxml",
                "Modificar Personal (SCME-CU03)");
    }

    @FXML
    private void handleBotonRegistrarEstudiante(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLRegistrarEstudiante.fxml",
                "Registrar Estudiante (SCME-CU05)");
    }

    private void handleBotonConsultarEstudiante(ActionEvent evento) {
        mostrarAvisoModuloNoHabilitado("Consultar Estudiante (SCME-CU06)");
    }

    @FXML
    private void handleBotonModificarEstudiante(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLModificarEstudiante.fxml",
                "Modificar Estudiante (SCME-CU07)");
    }

    @FXML
    private void handleBotonAsignarArea(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLAsignarArea.fxml",
                "Asignar Área Clínica (SCME-CU08)");
    }

    @FXML
    private void handleBotonRegistrarCurso(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLRegistrarCurso.fxml",
                "Registrar Curso (SCME-CU10)");
    }

    private void handleBotonModificarCursos(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLModificarCursos.fxml",
                "Modificar Cursos (SCME-CU12)");
    }

    private void handleBotonAsignarCurso(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLAsignarCursos.fxml","Asignar Curso (SCME-CU13)");
    }

    private void handleBotonConsultarAsistencias(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLConsultarAsistencias.fxml", "Consultar Asistencias (SCME-CU18)");
    }

    private void handleBotonModificarAsistencia(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLModificarAsistencia.fxml","Modificar Asistencia (SCME-CU19)");
    }

    @FXML
    private void handleBotonCerrarSesion(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("/scme/vista/FXMLIniciarSesion.fxml"));
            Parent raiz = cargador.load();
            Stage escenarioActual = (Stage) ((Node) evento.getSource()).getScene().getWindow();
            escenarioActual.setScene(new Scene(raiz));
            escenarioActual.setTitle("SCME - Iniciar Sesión");
            escenarioActual.centerOnScreen();
        } catch (IOException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al regresar a la pantalla de inicio de sesión.", excepcion);
            mostrarAlerta(Alert.AlertType.ERROR, "Error de navegación",
                    "No se pudo cargar la ventana de inicio de sesión.");
        }
    }

    private void abrirVentanaModulo(String rutaFxml, String tituloVentana) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent raiz = cargador.load();
            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle(tituloVentana);
            escenarioModulo.setScene(new Scene(raiz));
            escenarioModulo.showAndWait();
        } catch (IOException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al abrir la vista: " + rutaFxml, excepcion);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir módulo",
                    "No se pudo cargar la vista solicitada (" + tituloVentana + ").");
        }
    }

    private void mostrarAvisoModuloNoHabilitado(String nombreModulo) {
        mostrarAlerta(Alert.AlertType.INFORMATION, "Módulo no habilitado",
                "La opción \"" + nombreModulo + "\" no forma parte de los casos de uso "
                + "implementados en esta entrega.");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

}
