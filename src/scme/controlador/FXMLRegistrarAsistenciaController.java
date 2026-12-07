/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.sql.Timestamp;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.AsistenciaDM;
import scme.dominio.EstudianteDM;
import scme.dominio.pojo.Asistencia;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.dao.AsistenciaDAO;
import scme.modelo.dao.EstudianteDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLRegistrarAsistenciaController implements Initializable {
private static final Logger LOGGER = Logger.getLogger(
            FXMLRegistrarAsistenciaController.class.getName());
    private static final String FORMATO_RELOJ = "dd/MM/yyyy — hh:mm:ss a";
    private static final String TIPO_ENTRADA = "Entrada";
    private static final String TIPO_SALIDA = "Salida";
    private static final String ORIGEN_NORMAL = "Normal";
    private static final double SEGUNDOS_ACTUALIZACION = 1.0;

    @FXML
    private Label lblRelojServidor;
    @FXML
    private TextField txtMatricula;
    @FXML
    private ComboBox<String> cmbTipoRegistro;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnRegistrarAsistencia;

    private AsistenciaDM asistenciaDM;
    private EstudianteDM estudianteDM;
    private Timeline relojTimeline;

    /**
     * Inicializa el reloj en tiempo real y el catálogo de movimientos.
     *
     * @param url ubicación utilizada para resolver rutas relativas.
     * @param rb recursos utilizados para localizar el objeto raíz.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        asistenciaDM = new AsistenciaDM(new AsistenciaDAO());
        estudianteDM = new EstudianteDM(new EstudianteDAO());
        cmbTipoRegistro.setItems(FXCollections.observableArrayList(
                TIPO_ENTRADA, TIPO_SALIDA));
        iniciarReloj();
    }

    private void iniciarReloj() {
        DateTimeFormatter formateador =
                DateTimeFormatter.ofPattern(FORMATO_RELOJ);
        actualizarEtiquetaReloj(formateador);

        relojTimeline = new Timeline(new KeyFrame(
                Duration.seconds(SEGUNDOS_ACTUALIZACION),
                evento -> actualizarEtiquetaReloj(formateador)));
        relojTimeline.setCycleCount(Animation.INDEFINITE);
        relojTimeline.play();
    }
t
    private void actualizarEtiquetaReloj(DateTimeFormatter formateador) {
        lblRelojServidor.setText(LocalDateTime.now().format(formateador));
    }

    @FXML
    private void manejarBotonRegistrarAsistencia(ActionEvent evento) {
        String matricula = txtMatricula.getText();
        String tipoRegistro = cmbTipoRegistro.getValue();

        if (!Utilidades.esTextoValido(matricula) || tipoRegistro == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ASISTENCIA,
                    Alert.AlertType.WARNING);
        } else {
            registrarMovimiento(matricula, tipoRegistro);
        }
    }

    private void registrarMovimiento(String matricula, String tipoRegistro) {
        try {
            Estudiante estudiante =
                    estudianteDM.obtenerEstudiantePorMatricula(matricula);

            if (estudiante == null) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_BUSQUEDA_ESTUDIANTE,
                        ConstantesMensajesSistema.ESTUDIANTE_NO_ENCONTRADO,
                        Alert.AlertType.WARNING);
            } else {
                Asistencia asistencia = new Asistencia();
                asistencia.setIdEstudiante(estudiante.getIdEstudiante());
                asistencia.setTipoRegistro(tipoRegistro);
                asistencia.setOrigen(ORIGEN_NORMAL);
                asistencia.setFechaHora(
                        Timestamp.valueOf(LocalDateTime.now()));

                OperacionResultado resultado =
                        asistenciaDM.registrarAsistencia(asistencia);

                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_REGISTRO_ASISTENCIA,
                            resultado.getMensaje(),
                            Alert.AlertType.INFORMATION);
                    txtMatricula.clear();
                    cmbTipoRegistro.setValue(null);
                }
            }
        } catch (BaseDatosException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_REGISTRAR_ASISTENCIA,
                    excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void manejarBotonCancelar(ActionEvent evento) {
        if (relojTimeline != null) {
            relojTimeline.stop();
        }
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
    
}
