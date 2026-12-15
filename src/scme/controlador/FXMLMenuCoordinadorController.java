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
public class FXMLMenuCoordinadorController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(FXMLMenuCoordinadorController.class.getName());
    private static final String RUTA_FXML_ASIGNAR_TUTOR = "/scme/vista/FXMLAsignarTutor.fxml";
    private static final String TITULO_ASIGNAR_TUTOR = "Asignar Tutor Clínico (SCME-CU9)";
    private static final String RUTA_FXML_VALIDAR_CONSTANCIAS  ="/scme/vista/FXMLValidarConstancias.fxml";
    private static final String TITULO_VALIDAR_CONSTANCIAS = "Validar Constancias (SCME-CU22)";
    private static final String RUTA_FXML_GENERAR_REPORTES = "/scme/vista/FXMLGenerarReportes.fxml";
    private static final String TITULO_GENERAR_REPORTES = "Generar Reportes (SCME-CU24)";

    @FXML
    private Label lbUsuarioActivo;

    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
        if (usuario != null && usuario.getCorreo() != null) {
            lbUsuarioActivo.setText("Coordinador: " + usuario.getCorreo());
        }
    }

    private void handleBotonConsultarPersonal(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLConsultarPersonal.fxml","Consultar Personal (SCME-CU04)");
    }

    @FXML
    private void handleBotonAsignarTutor(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_FXML_ASIGNAR_TUTOR));
            Parent raiz = cargador.load();
            
            FXMLAsignarTutorController controlador = cargador.getController();
            
            if (controlador != null) {
                controlador.inicializarUsuario(usuarioSesion);
            }
            
            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle(TITULO_ASIGNAR_TUTOR);
            escenarioModulo.setScene(new Scene(raiz));
            escenarioModulo.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Error al abrir la vista: " + RUTA_FXML_ASIGNAR_TUTOR, ex);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el módulo", "No se pudo "
                    + "cargar la vista solicitada (" + TITULO_ASIGNAR_TUTOR + ").");
        }
    }

    @FXML
    private void handleBotonRegistrarGuardias(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLRegistrarGuardias.fxml",
                "Registrar Guardias (SCME-CU14)");
    }

    @FXML
    private void handleBotonModificarGuardias(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLModificarGuardias.fxml",
                "Modificar Guardias (SCME-CU16)");
    }

    private void handleBotonConsultarConstancias(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLConsultarConstancias.fxml","Consultar Constancias (SCME-CU21)");
    }

    @FXML
    private void handleBotonValidarConstancias(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_FXML_VALIDAR_CONSTANCIAS));
            Parent raiz = cargador.load();
            
            FXMLValidarConstanciasController controlador = cargador.getController();
            
            if (controlador != null) {
                controlador.inicializarUsuario(usuarioSesion);
            }
            
            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle(TITULO_VALIDAR_CONSTANCIAS);
            escenarioModulo.setScene(new Scene(raiz));
            escenarioModulo.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Error al abrir la vista: " + RUTA_FXML_VALIDAR_CONSTANCIAS, ex);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el módulo", 
                    "No se pudo cargar la vista solicitada (" + TITULO_VALIDAR_CONSTANCIAS + 
                            ").");
        }
    }

    @FXML
    private void handleBotonAsignarCalificacion(ActionEvent evento) {
        abrirVentanaModulo("/scme/vista/FXMLAsignarCalificacion.fxml",
                "Asignar Calificación (SCME-CU23)");
    }

    @FXML
    private void handleBotonGenerarReportes(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(RUTA_FXML_GENERAR_REPORTES));
            Parent raiz = cargador.load();
            
            FXMLGenerarReportesController controlador = cargador.getController();
            
            if (controlador != null) {
                controlador.inicializarUsuario(usuarioSesion);
            }
            
            Stage escenarioModulo = new Stage();
            escenarioModulo.initModality(Modality.APPLICATION_MODAL);
            escenarioModulo.setTitle(TITULO_GENERAR_REPORTES);
            escenarioModulo.setScene(new Scene(raiz));
            escenarioModulo.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Error al abrir la vista: " + RUTA_FXML_GENERAR_REPORTES, ex);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el módulo", 
                    "No se pudo cargar la vista solicitada (" + TITULO_GENERAR_REPORTES + ").");
        }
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
