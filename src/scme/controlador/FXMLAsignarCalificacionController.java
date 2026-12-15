/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import scme.dominio.CursoDM;
import scme.dominio.InscripcionDM;
import scme.dominio.pojo.Curso;
import scme.dominio.pojo.Inscripcion;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.dao.CursoDAO;
import scme.modelo.dao.InscripcionDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLAsignarCalificacionController implements Initializable {
    
    private static final Logger LOGGER = Logger.getLogger(FXMLAsignarCalificacionController.class.getName());
    private static final String PROPIEDAD_MATRICULA = "matriculaEstudiante";
    private static final String PROPIEDAD_ESTUDIANTE = "nombreEstudiante";
    private static final String PROPIEDAD_CALIFICACION = "calificacionFinal";
    private static final String CADENA_VACIA = "";
    private static final int SIN_CALIFICACIONES = 0;

    @FXML
    private ComboBox<Curso> cmbCurso;
    @FXML
    private TableView<Inscripcion> tblCalificaciones;
    @FXML
    private TableColumn<Inscripcion, String> colMatricula;
    @FXML
    private TableColumn<Inscripcion, String> colEstudiante;
    @FXML
    private TableColumn<Inscripcion, Double> colCalificacion;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardarCalificaciones;
    
    private InscripcionDM inscripcionDM;
    private CursoDM cursoDM;
    private ObservableList<Inscripcion> inscripciones;
    private ObservableList<Curso> cursosActivos;

    /**
     * Initializes the controller class.
     */
  @Override
    public void initialize(URL url, ResourceBundle rb) {
        inscripcionDM = new InscripcionDM(new InscripcionDAO());
        cursoDM = new CursoDM(new CursoDAO());
        cursosActivos = FXCollections.observableArrayList();
        inscripciones = FXCollections.observableArrayList();
        cmbCurso.setItems(cursosActivos);
        configurarTabla();
        cargarCursos();
    }

    private void configurarTabla() {
        colMatricula.setCellValueFactory(
                new PropertyValueFactory<>(PROPIEDAD_MATRICULA));
        colEstudiante.setCellValueFactory(
                new PropertyValueFactory<>(PROPIEDAD_ESTUDIANTE));
        colCalificacion.setCellValueFactory(
                new PropertyValueFactory<>(PROPIEDAD_CALIFICACION));

        colCalificacion.setCellFactory(columna -> crearCeldaCalificacion());
        tblCalificaciones.setItems(inscripciones);
    }

    private TableCell<Inscripcion, Double> crearCeldaCalificacion() {
        return new TableCell<Inscripcion, Double>() {
            private final TextField campoCalificacion = new TextField();

            {
                campoCalificacion.textProperty().addListener(
                        (obs, anterior, nuevo) -> {
                            Inscripcion inscripcion = (getTableRow() != null)
                                    ? (Inscripcion) getTableRow().getItem()
                                    : null;
                            actualizarCalificacionEnFila(inscripcion, nuevo);
                        });
            }

            @Override
            public void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);

                if (vacio || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    if (!campoCalificacion.isFocused()) {
                        String texto = (valor == null || Double.isNaN(valor))
                                ? CADENA_VACIA : String.valueOf(valor);
                        campoCalificacion.setText(texto);
                    }
                    setGraphic(campoCalificacion);
                }
            }
        };
    }

    private void actualizarCalificacionEnFila(Inscripcion inscripcion, String texto) {
     
        if (inscripcion == null) {
            return;
        }
        
        String valorLimpio = (texto != null) ? texto.trim() : CADENA_VACIA;
        if (valorLimpio.isEmpty()) {
            inscripcion.setCalificacionFinal(null);
        } else {
            try {
                inscripcion.setCalificacionFinal(Double.valueOf(valorLimpio));
            } catch (NumberFormatException ex) {
                inscripcion.setCalificacionFinal(Double.NaN);
            }
        }
    }

    private void cargarCursos() {
        try {
            List<Curso> cursos = cursoDM.obtenerCursosActivos();
            cursosActivos.setAll(cursos);
            btnGuardarCalificaciones.setDisable(cursosActivos.isEmpty());
        } catch (BaseDatosException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_CARGAR_CATALOGOS,
                    excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void manejarSeleccionCurso(ActionEvent evento) {
        Curso cursoSeleccionado = cmbCurso.getValue();
        inscripciones.clear();
        btnGuardarCalificaciones.setDisable(true);

        if (cursoSeleccionado != null) {
            try {
                List<Inscripcion> lista = inscripcionDM
                        .obtenerInscripcionesPorCurso(
                                cursoSeleccionado.getIdCurso());
                inscripciones.setAll(lista);
                btnGuardarCalificaciones.setDisable(inscripciones.isEmpty());
            } catch (BaseDatosException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_CARGAR_INSCRIPCIONES,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void manejarBotonGuardarCalificaciones(ActionEvent evento) {
        if (inscripciones.isEmpty()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_CALIFICACIONES,
                    ConstantesMensajesSistema.SIN_CALIFICACIONES_PARA_GUARDAR,
                    Alert.AlertType.WARNING);
        } else {
            guardarCalificacionesCapturadas();
        }
    }

    private void guardarCalificacionesCapturadas() {
        boolean tieneErrores = false;
        int totalGuardadas = SIN_CALIFICACIONES;

        try {
            for (Inscripcion inscripcion : inscripciones) {
                if (inscripcion.getCalificacionFinal() != null) {
                    OperacionResultado resultado =
                            inscripcionDM.asignarCalificacion(
                                    inscripcion.getIdInscripcion(),
                                    inscripcion.getCalificacionFinal());
                    if (resultado.isError()) {
                        tieneErrores = true;
                        Utilidades.mostrarAlertaSimple(
                                ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                                resultado.getMensaje(),
                                Alert.AlertType.WARNING);
                        break;
                    }
                    totalGuardadas++;
                }
            }

            if (!tieneErrores && totalGuardadas > SIN_CALIFICACIONES) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_CALIFICACIONES,
                        ConstantesMensajesSistema.CALIFICACIONES_GUARDADAS_EXITO,
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
            } else if (!tieneErrores) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_CALIFICACIONES,
                        ConstantesMensajesSistema.SIN_CALIFICACIONES_PARA_GUARDAR,
                        Alert.AlertType.WARNING);
            }
        } catch (BaseDatosException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_ASIGNAR_CALIFICACION,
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
