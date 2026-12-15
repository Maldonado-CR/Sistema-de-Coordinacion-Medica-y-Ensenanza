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
import javafx.stage.Modality;
import javafx.stage.Stage;
import scme.dominio.pojo.Usuario;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLMenuEstudianteController implements Initializable {

    private static final Logger LOGGER =
            Logger.getLogger(FXMLMenuEstudianteController.class.getName());
    private static final String RUTA_FXML_REGISTRAR_ASISTENCIA = 
            "/scme/vista/FXMLRegistrarAsistencia.fxml";
    private static final String TITULO_REGISTRAR_ASISTENCIA = "Registrar Asistencia (SCME-CU17)";
    private static final String ERROR_ABRIR_REGISTRAR_ASISTENCIA = "Error al abrir Registrar Asistencia";
    private static final String MENSAJE_ERROR_REGISTRAR_ASISTENCIA = "No se pudo cargar "
            + "la vista de registro de asistencia.";
    private static final String RUTA_FXML_ANIADIR_CONSTANCIA = "/scme/vista/FXMLAniadirConstancia.fxml";
    private static final String TITULO_ANIADIR_CONSTANCIA = "Añadir Constancia (SCME-CU20)";
    private static final String ERROR_ABRIR_ANIADIR_CONSTANCIA = "Error al abrir Añadir Constancia.";
    private static final String MENSAJE_ERROR_ANIADIR_CONSTANCIA = "No se pudo cargar "
            + "la vista para añadir constancia.";

    @FXML
    private Label lbUsuarioActivo;

    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
        if (usuario != null && usuario.getCorreo() != null) {
            lbUsuarioActivo.setText("Estudiante: " + usuario.getCorreo());
        }
    }

    private void handleBotonConsultarCursos(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLConsultarCursos.fxml",
                "Consultar Cursos (SCME-CU11)");
    }

    @FXML
    private void handleBotonConsultarHorario(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("/scme/vista/FXMLConsultarHorario.fxml"));
            Parent raiz = cargador.load();
            FXMLConsultarHorarioController controlador = cargador.getController();
            controlador.inicializarUsuario(usuarioSesion);

            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle("Consultar Horario y Guardias (SCME-CU15)");
            escenarioModulo.setScene(new Scene(raiz));
            escenarioModulo.showAndWait();
        } catch (IOException excepcion) {
            LOGGER.log(Level.SEVERE, "Error al abrir Consultar Horario.", excepcion);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir módulo",
                    "No se pudo cargar la vista de consulta de horarios.");
        }
    }

    @FXML
    private void handleBotonRegistrarAsistencia(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_FXML_REGISTRAR_ASISTENCIA));
            Parent raiz = cargador.load();
            FXMLRegistrarAsistenciaController controlador = cargador.getController();
            
            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle(TITULO_REGISTRAR_ASISTENCIA);
            escenarioModulo.setScene(new Scene(raiz));
            if (controlador != null) {
                escenarioModulo.setOnHidden(eventoCierre -> controlador.detenerReloj());
            }
            escenarioModulo.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, ERROR_ABRIR_REGISTRAR_ASISTENCIA, ex);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el módulo", 
                    MENSAJE_ERROR_REGISTRAR_ASISTENCIA);
        }
    }

    @FXML
    private void handleBotonAniadirConstancia(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource(RUTA_FXML_ANIADIR_CONSTANCIA));
            Parent raiz = cargador.load();
            FXMLAniadirConstanciaController controlador = cargador.getController();
            
            if (controlador != null) {
                controlador.inicializarUsuario(usuarioSesion);
            }
            
            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle(TITULO_ANIADIR_CONSTANCIA);
            escenarioModulo.setScene(new Scene(raiz));
            escenarioModulo.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, ERROR_ABRIR_ANIADIR_CONSTANCIA, ex);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el módulo", 
                    MENSAJE_ERROR_ANIADIR_CONSTANCIA);
        }
    }

    private void handleBotonVisualizarNotificacion(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLVisualizarNotificacion.fxml",
                "Visualizar Notificación (SCME-CU25)");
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
