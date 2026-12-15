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
import javafx.collections.ObservableList;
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
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.TipoRegistroAsistencia;
import scme.modelo.dao.AsistenciaDAO;
import scme.modelo.dao.EstudianteDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;
import scme.utilidades.ValidadorCampos;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLRegistrarAsistenciaController implements Initializable {
private static final Logger LOGGER = Logger.getLogger(
            FXMLRegistrarAsistenciaController.class.getName());
    private static final String FORMATO_RELOJ = "dd/MM/yyyy — hh:mm:ss a";
    private static final String ORIGEN_NORMAL = "Normal";
    private static final double SEGUNDOS_ACTUALIZACION = 1.0;

    @FXML
    private Label lblRelojServidor;
    @FXML
    private TextField txtMatricula;
    @FXML
    private ComboBox<TipoRegistroAsistencia> cmbTipoRegistro;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnRegistrarAsistencia;

    private AsistenciaDM asistenciaDM;
    private EstudianteDM estudianteDM;
    private ObservableList<TipoRegistroAsistencia> tiposMovimiento;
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
        tiposMovimiento = FXCollections.observableArrayList(
                TipoRegistroAsistencia.values());
        cmbTipoRegistro.setItems(tiposMovimiento);
        iniciarReloj();
    }
    
    public void detenerReloj() {
        if (relojTimeline != null) {
            relojTimeline.stop();
        }
    }

    private void iniciarReloj() {
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern(FORMATO_RELOJ);
        actualizarEtiquetaReloj(formateador);

        relojTimeline = new Timeline(new KeyFrame(Duration.seconds(SEGUNDOS_ACTUALIZACION),
                evento -> actualizarEtiquetaReloj(formateador)));
        relojTimeline.setCycleCount(Animation.INDEFINITE);
        relojTimeline.play();
    }
    
    private void actualizarEtiquetaReloj(DateTimeFormatter formateador) {
        lblRelojServidor.setText(LocalDateTime.now().format(formateador));
    }

    @FXML
    private void manejarBotonRegistrarAsistencia(ActionEvent evento) {
        String matricula = txtMatricula.getText();
        TipoRegistroAsistencia tipoSeleccionado = cmbTipoRegistro.getValue();

        if (!Utilidades.esTextoValido(matricula) || tipoSeleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ASISTENCIA,
                    Alert.AlertType.WARNING);
        } else if (!ValidadorCampos.esMatriculaValida(matricula)) {
            Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.MATRICULA_FORMATO_INVALIDO, Alert.AlertType.WARNING);
        } else {
            registrarMovimiento(matricula.trim(), tipoSeleccionado.getDescripcion());
        }
    }

    private void registrarMovimiento(String matricula, String tipoRegistro) {
        try {
            Estudiante estudiante
                    = estudianteDM.obtenerEstudiantePorMatricula(matricula);

            if (estudiante == null || estudiante.getIdEstatus() != EstatusUsuarioEnum.ACTIVO.getIdEstatus()) {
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

                OperacionResultado resultado
                        = asistenciaDM.registrarAsistencia(asistencia);

                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_REGISTRO_ASISTENCIA,
                            resultado.getMensaje(), Alert.AlertType.INFORMATION);
                    txtMatricula.clear();
                    cmbTipoRegistro.setValue(null);
                }
            }
        } catch (BaseDatosException ex) {
            LOGGER.log(Level.SEVERE, ConstantesMensajesSistema.ERROR_REGISTRAR_ASISTENCIA, ex);
            Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void manejarBotonCancelar(ActionEvent evento) {
        detenerReloj();
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
