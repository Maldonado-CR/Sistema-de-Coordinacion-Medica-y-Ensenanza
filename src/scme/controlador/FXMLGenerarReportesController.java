/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
import scme.dominio.pojo.enumeraciones.TipoReporte;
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
    private static final String TITULO_GUARDAR_PDF = "Guardar Reporte PDF";
    private static final String DESCRIPCION_PDF = "Archivos PDF (*.pdf)";
    private static final String EXTENSION_PDF = "*.pdf";
    private static final String CADENA_VACIA  ="";
    private static final int INDICE_CLAVE = 0;
    private static final int INDICE_CONCEPTO = 1;
    private static final int INDICE_METRICA = 2;
    private static final int INDICE_ESTATUS = 3;
    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int ID_ESTUDIANTE_POR_DEFECTO = 1;

    @FXML
    private ComboBox<TipoReporte> cmbTipoReporte;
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
    private ObservableList<TipoReporte> tiposReporte;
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
        documentoGeneradoDM = new DocumentoGeneradoDM(new DocumentoGeneradoDAO());
        tiposReporte = FXCollections.observableArrayList(TipoReporte.values());
        filasReporte = FXCollections.observableArrayList();
        cmbTipoReporte.setItems(tiposReporte);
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
                dato -> new SimpleStringProperty(dato.getValue()[INDICE_CLAVE]));
        colConcepto.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[INDICE_CONCEPTO]));
        colMetrica.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[INDICE_METRICA]));
        colEstatus.setCellValueFactory(
                dato -> new SimpleStringProperty(dato.getValue()[INDICE_ESTATUS]));
        tblVistaPreviaReporte.setItems(filasReporte);
    }

    @FXML
    private void manejarBotonGenerarVista(ActionEvent evento) {
        TipoReporte tipoReporte = cmbTipoReporte.getValue();
        LocalDate fechaInicio = dpFechaInicio.getValue();
        LocalDate fechaFin = dpFechaFin.getValue();

        if (tipoReporte == null || fechaInicio == null || fechaFin == null) {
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
            cargarDatosReporte(tipoReporte, fechaInicio, fechaFin);
        }
    }
    
    private void cargarDatosReporte(TipoReporte tipoReporte, LocalDate fechaInicio, 
            LocalDate fechaFin) {
        try {
            List<String[]> datos = documentoGeneradoDM.obtenerDatosReporte(
                    tipoReporte, Date.valueOf(fechaInicio),
                    Date.valueOf(fechaFin));
            filasReporte.setAll(datos);
            
            if (filasReporte.isEmpty()) {
                Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_REPORTES, 
                        ConstantesMensajesSistema.SIN_DATOS_REPORTE, Alert.AlertType.INFORMATION);
            }
        } catch (BaseDatosException ex) {
            LOGGER.log(Level.SEVERE, ConstantesMensajesSistema.ERROR_CARGAR_DATOS_FORMULARIO, ex);
            Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR, 
                    ex.getMessage(), Alert.AlertType.ERROR);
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
                escribirPdfValido(archivoDestino);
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
    
    private void escribirPdfValido(File archivoDestino) throws IOException {
        TipoReporte tipoReporte = cmbTipoReporte.getValue();
        String nombreReporte = (tipoReporte != null) ? tipoReporte.getDescripcion()
                : CADENA_VACIA;
        
        List<String> lineas = new ArrayList<>();
        lineas.add("SCME - Reporte de " + nombreReporte);
        lineas.add("Periodo: " + dpFechaInicio.getValue() + " a " + dpFechaFin.getValue());
        lineas.add("---------------------------------------------------------");
        
        for (String[] fila : filasReporte) {
            lineas.add(fila[INDICE_CLAVE] + " | " + fila[INDICE_CONCEPTO] + " | " 
                    + fila[INDICE_METRICA] + " | " + fila[INDICE_ESTATUS]);
        }
        
        StringBuilder contenido = new StringBuilder();
        contenido.append("BT\n/F1 11 Tf\n50 750 Td\n15 TL\n");
        for (String linea : lineas) {
           contenido.append("(")
                    .append(escaparTextoPdf(linea))
                    .append(") Tj T*\n");
        }
        contenido.append("ET\n");

        byte[] flujoBytes = contenido.toString()
                .getBytes(StandardCharsets.ISO_8859_1);

        try (FileOutputStream salida = new FileOutputStream(archivoDestino)) {
            List<Integer> offsets = new ArrayList<>();
            int posicion = 0;

            posicion += escribir(salida, "%PDF-1.4\n");
            offsets.add(posicion);
            posicion += escribir(salida,
                    "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
            offsets.add(posicion);
            posicion += escribir(salida,
                    "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
            offsets.add(posicion);
            posicion += escribir(salida,
                    "3 0 obj\n<< /Type /Page /Parent 2 0 R "
                    + "/MediaBox [0 0 612 792] "
                    + "/Resources << /Font << /F1 4 0 R >> >> "
                    + "/Contents 5 0 R >>\nendobj\n");
            offsets.add(posicion);
            posicion += escribir(salida,
                    "4 0 obj\n<< /Type /Font /Subtype /Type1 "
                    + "/BaseFont /Helvetica >>\nendobj\n");
            offsets.add(posicion);
            posicion += escribir(salida,
                    "5 0 obj\n<< /Length " + flujoBytes.length
                    + " >>\nstream\n");
            salida.write(flujoBytes);
            posicion += flujoBytes.length;
            posicion += escribir(salida, "endstream\nendobj\n");

            int inicioXref = posicion;
            escribir(salida, "xref\n0 6\n0000000000 65535 f \n");
            for (Integer offset : offsets) {
                escribir(salida, String.format("%010d 00000 n \n", offset));
            }
            escribir(salida,
                    "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n"
                    + inicioXref + "\n%%EOF");
        }
    }

    private int escribir(FileOutputStream salida, String texto)
            throws IOException {
        byte[] bytes = texto.getBytes(StandardCharsets.ISO_8859_1);
        salida.write(bytes);
        return bytes.length;
    }

    private String escaparTextoPdf(String texto) {
        if (texto == null) {
            return CADENA_VACIA;
        }
        return texto.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private DocumentoGenerado construirDocumento(File archivoDestino) {
        DocumentoGenerado documento = new DocumentoGenerado();
        TipoReporte tipoReporte = cmbTipoReporte.getValue();
        documento.setTipoOficio((tipoReporte != null)
                ? tipoReporte.getDescripcion()
                : CADENA_VACIA);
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
