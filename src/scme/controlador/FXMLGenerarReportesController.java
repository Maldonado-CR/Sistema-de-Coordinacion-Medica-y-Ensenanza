/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import scme.dominio.DocumentoGeneradoDM;
import scme.dominio.pojo.DocumentoGenerado;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.modelo.dao.DocumentoGeneradoDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLGenerarReportesController implements Initializable {

   private static final Logger LOGGER = Logger.getLogger(
            FXMLGenerarReportesController.class.getName());
    private static final String REPORTE_ASISTENCIAS = "Asistencias";
    private static final String REPORTE_CURSOS = "Cursos";
    private static final String REPORTE_GUARDIAS = "Guardias";
    private static final String TITULO_GUARDAR_PDF = "Guardar Reporte PDF";
    private static final String DESCRIPCION_PDF = "Archivos PDF (*.pdf)";
    private static final String EXTENSION_PDF = "*.pdf";
    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int ID_ESTUDIANTE_POR_DEFECTO = 1;

    @FXML
    private ComboBox<String> cmbTipoReporte;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private DatePicker dpFechaFin;
    @FXML
    private Button btnGenerarVista;
    @FXML
    private TableView<String[]> tblVistaPreviaReporte;
    @FXML
    private TableColumn<String[], String> colClave;
    @FXML
    private TableColumn<String[], String> colConcepto;
    @FXML
    private TableColumn<String[], String> colMetrica;
    @FXML
    private TableColumn<String[], String> colEstatus;
    @FXML
    private Button btnRegresar;
    @FXML
    private Button btnExportarPDF;

    private DocumentoGeneradoDM documentoGeneradoDM;
    private ObservableList<String[]> filasReporte;
    private Usuario usuarioSesion;

    /**
     * Inicializa los tipos de reporte y configura la tabla de vista previa.
     *
     * @param url ubicación utilizada para resolver rutas relativas.
     * @param rb recursos utilizados para localizar el objeto raíz.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        documentoGeneradoDM =
                new DocumentoGeneradoDM(new DocumentoGeneradoDAO());
        filasReporte = FXCollections.observableArrayList();
        cmbTipoReporte.setItems(FXCollections.observableArrayList(
                REPORTE_ASISTENCIAS, REPORTE_CURSOS, REPORTE_GUARDIAS));
        configurarTabla();
    }

    /**
     * Recibe al usuario autenticado que genera el documento.
     *
     * @param usuario usuario en sesión.
     */
    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
    }

    private void configurarTabla() {
        colClave.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[0]));
        colConcepto.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[1]));
        colMetrica.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[2]));
        colEstatus.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[3]));
        tblVistaPreviaReporte.setItems(filasReporte);
    }

    @FXML
    private void manejarBotonGenerarVista(ActionEvent evento) {
        String tipoReporte = cmbTipoReporte.getValue();
        LocalDate fechaInicio = dpFechaInicio.getValue();
        LocalDate fechaFin = dpFechaFin.getValue();

        if (!Utilidades.esTextoValido(tipoReporte)
                || fechaInicio == null || fechaFin == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_REPORTE,
                    Alert.AlertType.WARNING);
        } else if (fechaFin.isBefore(fechaInicio)) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.FECHAS_REPORTE_INVALIDAS,
                    Alert.AlertType.WARNING);
        } else {
            filasReporte.clear();
            filasReporte.add(new String[]{
                tipoReporte.toUpperCase(),
                "Periodo: " + fechaInicio + " a " + fechaFin,
                "Listo para exportar",
                "Vigente"
            });
        }
    }

    @FXML
    private void manejarBotonExportarPdf(ActionEvent evento) {
        if (filasReporte.isEmpty()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_REPORTES,
                    ConstantesMensajesSistema.SIN_DATOS_REPORTE,
                    Alert.AlertType.WARNING);
        } else {
            exportarYRegistrarDocumento();
        }
    }

    private void exportarYRegistrarDocumento() {
        FileChooser selector = new FileChooser();
        selector.setTitle(TITULO_GUARDAR_PDF);
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(DESCRIPCION_PDF, EXTENSION_PDF));

        Stage escenario = (Stage) btnExportarPDF.getScene().getWindow();
        File archivoDestino = selector.showSaveDialog(escenario);

        if (archivoDestino != null) {
            try {
                escribirArchivoReporte(archivoDestino);
                DocumentoGenerado documento =
                        construirDocumento(archivoDestino);
                OperacionResultado resultado =
                        documentoGeneradoDM.registrarDocumentoGenerado(
                                documento);

                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_REPORTES,
                            resultado.getMensaje(),
                            Alert.AlertType.INFORMATION);
                }
            } catch (IOException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_EXPORTAR_PDF,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_REPORTES,
                        ConstantesMensajesSistema.ERROR_EXPORTAR_PDF,
                        Alert.AlertType.ERROR);
            } catch (BaseDatosException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_REGISTRAR_DOCUMENTO,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    private void escribirArchivoReporte(File archivoDestino)
            throws IOException {
        try (FileWriter escritor = new FileWriter(archivoDestino)) {
            escritor.write("SCME - Reporte: " + cmbTipoReporte.getValue()
                    + "\n");
            escritor.write("Periodo: " + dpFechaInicio.getValue()
                    + " a " + dpFechaFin.getValue() + "\n");
        }
    }

    private DocumentoGenerado construirDocumento(File archivoDestino) {
        DocumentoGenerado documento = new DocumentoGenerado();
        documento.setTipoOficio(cmbTipoReporte.getValue());
        documento.setNombreArchivo(archivoDestino.getName());
        documento.setRutaArchivo(archivoDestino.getAbsolutePath());
        documento.setIdEstudiante(ID_ESTUDIANTE_POR_DEFECTO);
        int idGenerador = (usuarioSesion != null)
                ? usuarioSesion.getIdUsuario()
                : ID_USUARIO_POR_DEFECTO;
        documento.setIdUsuarioGenerador(idGenerador);
        return documento;
    }

    @FXML
    private void manejarBotonRegresar(ActionEvent evento) {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }
}
