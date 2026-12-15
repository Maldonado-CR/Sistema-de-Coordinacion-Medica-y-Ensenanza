/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import scme.dominio.ConstanciaDM;
import scme.dominio.InscripcionDM;
import scme.dominio.pojo.Constancia;
import scme.dominio.pojo.Inscripcion;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusConstancia;
import scme.modelo.dao.ConstanciaDAO;
import scme.modelo.dao.InscripcionDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLAniadirConstanciaController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(
            FXMLAniadirConstanciaController.class.getName());
    private static final String TITULO_SELECTOR_PDF =
            "Seleccionar Constancia PDF";
    private static final String DESCRIPCION_FILTRO_PDF = "Archivos PDF (*.pdf)";
    private static final String EXTENSION_FILTRO_PDF = "*.pdf";

    @FXML
    private ComboBox<Inscripcion> cmbCursoInscrito;
    @FXML
    private TextField txtRutaArchivo;
    @FXML
    private Button btnExaminar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnSubirConstancia;

    private ConstanciaDM constanciaDM;
    private InscripcionDM inscripcionDM;
    private ObservableList<Inscripcion> cursosInscritos;
    private File archivoSeleccionado;
    private Usuario usuarioSesion;

    /**
     * Inicializa el gestor de dominio de constancias.
     *
     * @param url ubicación utilizada para resolver rutas relativas.
     * @param rb recursos utilizados para localizar el objeto raíz.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        constanciaDM = new ConstanciaDM(new ConstanciaDAO());
        inscripcionDM = new InscripcionDM(new InscripcionDAO());
        cursosInscritos = FXCollections.observableArrayList();
        cmbCursoInscrito.setItems(cursosInscritos);
    }

    /**
     * Recibe al usuario en sesión y carga sus cursos inscritos.
     *
     * @param usuario usuario autenticado en el sistema.
     */
    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
        cargarCursosInscritos();
    }
    
    private void cargarCursosInscritos() {
        if (usuarioSesion != null) {
            try {
                List<Inscripcion> inscripciones = inscripcionDM.obtenerInscripcionesPorUsuario(
                usuarioSesion.getIdUsuario());
                cursosInscritos.setAll(inscripciones);
                
                if (cursosInscritos.isEmpty()) {
                    btnExaminar.setDisable(true);
                    btnSubirConstancia.setDisable(true);
                    Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_CONSTANCIA,
                            ConstantesMensajesSistema.SIN_CURSOS_PARA_CONSTANCIA,
                            Alert.AlertType.INFORMATION);
                }
            } catch (BaseDatosException ex) {
                LOGGER.log(Level.SEVERE, ConstantesMensajesSistema.ERROR_CARGAR_INSCRIPCIONES,
                        ex);
                Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        ex.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void manejarBotonExaminar(ActionEvent evento) {
        FileChooser selectorArchivo = new FileChooser();
        selectorArchivo.setTitle(TITULO_SELECTOR_PDF);
        selectorArchivo.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        DESCRIPCION_FILTRO_PDF, EXTENSION_FILTRO_PDF));

        Stage escenario = (Stage) btnExaminar.getScene().getWindow();
        File archivo = selectorArchivo.showOpenDialog(escenario);

        if (archivo != null) {
            archivoSeleccionado = archivo;
            txtRutaArchivo.setText(archivo.getAbsolutePath());
        }
    }

    @FXML
    private void manejarBotonSubirConstancia(ActionEvent evento) {
        Inscripcion inscripcion = cmbCursoInscrito.getValue();
        Constancia constancia = new Constancia();

        if (inscripcion != null) {
            constancia.setIdInscripcion(inscripcion.getIdInscripcion());
        }
        if (archivoSeleccionado != null) {
            constancia.setNombreArchivo(archivoSeleccionado.getName());
            constancia.setRutaArchivo(archivoSeleccionado.getAbsolutePath());
        }
        constancia.setEstatusValidacion(EstatusConstancia.PENDIENTE.getDescripcion());

        try {
            OperacionResultado resultado =
                    constanciaDM.registrarConstancia(constancia);

            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                        resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_CONSTANCIA,
                        resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
            }
        } catch (BaseDatosException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_REGISTRAR_CONSTANCIA,
                    excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void manejarBotonCancelar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
