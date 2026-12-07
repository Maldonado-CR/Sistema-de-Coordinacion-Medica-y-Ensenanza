/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import scme.dominio.ConstanciaDM;
import scme.dominio.contrato.IConstanciaRepositorio;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusConstancia;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLValidarConstanciasController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(
            FXMLValidarConstanciasController.class.getName());
    private static final String PREFIJO_ESTUDIANTE = "Estudiante: ";
    private static final String PREFIJO_CURSO = "Curso: ";
    private static final String SIN_DATO = "--";
    private static final int ID_REVISOR_POR_DEFECTO = 1;

    @FXML
    private ComboBox<Constancia> cmbConstanciaPendiente;
    @FXML
    private Label lblInfoEstudiante;
    @FXML
    private Label lblInfoCurso;
    @FXML
    private Button btnVerDocumentoPDF;
    @FXML
    private TextArea txtComentariosAdmin;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnRechazar;
    @FXML
    private Button btnAprobar;

    private ConstanciaDM constanciaDM;
    private Usuario usuarioSesion;

    /**
     * Inicializa el gestor de constancias y carga las solicitudes pendientes.
     *
     * @param url ubicación utilizada para resolver rutas relativas.
     * @param rb recursos utilizados para localizar el objeto raíz.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        constanciaDM = new ConstanciaDM((IConstanciaRepositorio) new ConstanciaDAO());
        //cargarConstanciasPendientes();
    }

    /**
     * Recibe al coordinador autenticado que emitirá el dictamen.
     *
     * @param usuario usuario en sesión.
     */
    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
    }

    /*private void cargarConstanciasPendientes() {
        try {
            List<Constancia> pendientes =
                    constanciaDM.obtenerConstanciasPendientes();
            cmbConstanciaPendiente.setItems(
                    FXCollections.observableArrayList(pendientes));
            limpiarDetalle();
        } catch (BaseDatosException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO,
                    excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }
*/
    @FXML
    private void manejarSeleccionConstancia(ActionEvent evento) {
        Constancia seleccionada = cmbConstanciaPendiente.getValue();
        if (seleccionada == null) {
            limpiarDetalle();
        } else {
            lblInfoEstudiante.setText(
                    PREFIJO_ESTUDIANTE + seleccionada.getNombreEstudiante());
            lblInfoCurso.setText(
                    PREFIJO_CURSO + seleccionada.getNombreCurso());
            btnVerDocumentoPDF.setDisable(false);
        }
    }

    @FXML
    private void manejarBotonAbrirPdf(ActionEvent evento) {
        Constancia seleccionada = cmbConstanciaPendiente.getValue();
        if (seleccionada == null
                || !Utilidades.esTextoValido(seleccionada.getRutaArchivo())) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CONSTANCIA,
                    ConstantesMensajesSistema.ARCHIVO_CONSTANCIA_NO_ENCONTRADO,
                    Alert.AlertType.WARNING);
        } else {
            abrirArchivoPdf(seleccionada.getRutaArchivo());
        }
    }

    private void abrirArchivoPdf(String rutaArchivo) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists() || !Desktop.isDesktopSupported()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CONSTANCIA,
                    ConstantesMensajesSistema.ARCHIVO_CONSTANCIA_NO_ENCONTRADO,
                    Alert.AlertType.WARNING);
        } else {
            try {
                Desktop.getDesktop().open(archivo);
            } catch (IOException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_ABRIR_ARCHIVO_PDF,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_CONSTANCIA,
                        ConstantesMensajesSistema.ERROR_ABRIR_ARCHIVO_PDF,
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void manejarBotonAprobar(ActionEvent evento) {
        //procesarDictamen(EstatusConstancia.APROBADA);
    }

    @FXML
    private void manejarBotonRechazar(ActionEvent evento) {
        if (!Utilidades.esTextoValido(txtComentariosAdmin.getText())) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.MOTIVO_RECHAZO_OBLIGATORIO,
                    Alert.AlertType.WARNING);
        } else {
            //SprocesarDictamen(EstatusConstancia.RECHAZADA);
        }
    }

    /*private void procesarDictamen(EstatusConstancia estatus) {
        Constancia seleccionada = cmbConstanciaPendiente.getValue();
        if (seleccionada == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.SELECCIONAR_CONSTANCIA_VALIDAR,
                    Alert.AlertType.WARNING);
        } else {
            int idRevisor = (usuarioSesion != null)
                    ? usuarioSesion.getIdUsuario()
                    : ID_REVISOR_POR_DEFECTO;

            try {
                OperacionResultado resultado = constanciaDM.validarConstancia(
                        seleccionada,
                        estatus.getDescripcion(),
                        txtComentariosAdmin.getText(),
                        idRevisor);

                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_CONSTANCIA,
                            resultado.getMensaje(),
                            Alert.AlertType.INFORMATION);
                    txtComentariosAdmin.clear();
                    cargarConstanciasPendientes();
                }
            } catch (BaseDatosException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_VALIDAR_CONSTANCIA,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }*/

    @FXML
    private void manejarBotonCancelar(ActionEvent evento) {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }

    private void limpiarDetalle() {
        lblInfoEstudiante.setText(PREFIJO_ESTUDIANTE + SIN_DATO);
        lblInfoCurso.setText(PREFIJO_CURSO + SIN_DATO);
        btnVerDocumentoPDF.setDisable(true);
    }
}
