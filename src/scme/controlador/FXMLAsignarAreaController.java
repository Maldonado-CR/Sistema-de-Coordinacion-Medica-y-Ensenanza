/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;
import scme.dominio.AsignacionAreaDM;
import scme.dominio.pojo.Area;
import scme.dominio.pojo.AsignacionArea;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.modelo.dao.AsignacionAreaDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLAsignarAreaController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLAsignarAreaController.class.getName());

    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int MES_ENERO = 1;
    private static final int MES_INICIO_PRIMER_PERIODO = 2;
    private static final int MES_FIN_PRIMER_PERIODO = 7;
    private static final int DESPLAZAMIENTO_ANIO = 1;

    private static final String CADENA_VACIA = "";
    private static final String ESPACIO = " ";
    private static final String SEPARADOR_GUION = " - ";
    private static final String FORMATO_NOTA_CUPO =
            "Cupo disponible en %s: %d lugar(es). La asignación actualizará el historial de rotaciones.";
    private static final String FORMATO_PERIODO_FEBRERO_JULIO = "Febrero - Julio %d";
    private static final String FORMATO_PERIODO_AGOSTO_ENERO = "Agosto %d - Enero %d";

    @FXML
    private ComboBox<Estudiante> cmbEstudiante;
    @FXML
    private ComboBox<Area> cmbAreaClinica;
    @FXML
    private DatePicker dpFechaAsignacion;
    @FXML
    private Label lblNotaCupo;

    private AsignacionAreaDM asignacionAreaDM;
    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        asignacionAreaDM = new AsignacionAreaDM(new AsignacionAreaDAO());
        configurarComboEstudiantes();
        configurarComboAreas();
        cargarCatalogosIniciales();
    }

    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleBotonConfirmarAsignacion(ActionEvent evento) {
        Estudiante estudianteSeleccionado = cmbEstudiante.getValue();
        Area areaSeleccionada = cmbAreaClinica.getValue();
        LocalDate fechaInicio = dpFechaAsignacion.getValue();

        if (estudianteSeleccionado == null || areaSeleccionada == null || fechaInicio == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_ASIGNACION,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ASIGNACION,
                    Alert.AlertType.WARNING);
        } else {
            AsignacionArea nuevaAsignacion = new AsignacionArea();
            nuevaAsignacion.setIdEstudiante(estudianteSeleccionado.getIdEstudiante());
            nuevaAsignacion.setFechaInicio(fechaInicio.toString());
            nuevaAsignacion.setPeriodo(calcularPeriodoSemestral(fechaInicio));

            try {
                OperacionResultado resultado = asignacionAreaDM.asignarAreaEstudiante(
                        nuevaAsignacion, areaSeleccionada, obtenerIdUsuarioEjecutor());

                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_ASIGNACION,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_ASIGNACION_AREA,
                            resultado.getMensaje(),
                            Alert.AlertType.INFORMATION);
                    limpiarFormulario();
                    cerrarVentana(evento);
                }
            } catch (BaseDatosException excepcion) {
                BITACORA.log(Level.SEVERE,
                        "Error de base de datos al asignar área clínica.", excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleBotonCancelar(ActionEvent evento) {
        limpiarFormulario();
        cerrarVentana(evento);
    }

    private void configurarComboEstudiantes() {
        cmbEstudiante.setCellFactory(lista -> new ListCell<Estudiante>() {
            @Override
            protected void updateItem(Estudiante estudiante, boolean vacio) {
                super.updateItem(estudiante, vacio);
                setText(vacio || estudiante == null ? null : formatearEstudiante(estudiante));
            }
        });
        cmbEstudiante.setButtonCell(new ListCell<Estudiante>() {
            @Override
            protected void updateItem(Estudiante estudiante, boolean vacio) {
                super.updateItem(estudiante, vacio);
                setText(vacio || estudiante == null ? null : formatearEstudiante(estudiante));
            }
        });
    }

    private void configurarComboAreas() {
        cmbAreaClinica.setCellFactory(lista -> new ListCell<Area>() {
            @Override
            protected void updateItem(Area area, boolean vacio) {
                super.updateItem(area, vacio);
                setText(vacio || area == null ? null : area.getNombreArea());
            }
        });
        cmbAreaClinica.setButtonCell(new ListCell<Area>() {
            @Override
            protected void updateItem(Area area, boolean vacio) {
                super.updateItem(area, vacio);
                setText(vacio || area == null ? null : area.getNombreArea());
            }
        });

        cmbAreaClinica.valueProperty().addListener(
                (observable, areaAnterior, areaActual) -> actualizarInformacionCupo(areaActual));
    }

    private void cargarCatalogosIniciales() {
        try {
            List<Estudiante> estudiantes = asignacionAreaDM.obtenerEstudiantesActivos();
            List<Area> areas = asignacionAreaDM.obtenerAreasActivas();
            cmbEstudiante.setItems(FXCollections.observableArrayList(estudiantes));
            cmbAreaClinica.setItems(FXCollections.observableArrayList(areas));
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al cargar listas de estudiantes o áreas clínicas.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void actualizarInformacionCupo(Area areaSeleccionada) {
        if (areaSeleccionada == null) {
            lblNotaCupo.setText("Nota: La asignación actualizará el historial de rotaciones del estudiante.");
        } else {
            try {
                int cupoDisponible = asignacionAreaDM.obtenerCupoDisponibleArea(areaSeleccionada);
                lblNotaCupo.setText(String.format(
                        FORMATO_NOTA_CUPO, areaSeleccionada.getNombreArea(), cupoDisponible));
            } catch (BaseDatosException excepcion) {
                BITACORA.log(Level.WARNING,
                        "No se pudo consultar el cupo del área seleccionada.", excepcion);
                lblNotaCupo.setText("Nota: La asignación actualizará el historial de rotaciones del estudiante.");
            }
        }
    }

    private String formatearEstudiante(Estudiante estudiante) {
        String apellidoMaterno = Utilidades.esTextoValido(estudiante.getApellidoMaterno())
                ? ESPACIO + estudiante.getApellidoMaterno().trim()
                : CADENA_VACIA;
        return estudiante.getMatricula() + SEPARADOR_GUION
                + estudiante.getNombre() + ESPACIO + estudiante.getApellidoPaterno()
                + apellidoMaterno;
    }

    private String calcularPeriodoSemestral(LocalDate fecha) {
        String periodo;
        int mes = fecha.getMonthValue();
        int anio = fecha.getYear();

        if (mes >= MES_INICIO_PRIMER_PERIODO && mes <= MES_FIN_PRIMER_PERIODO) {
            periodo = String.format(FORMATO_PERIODO_FEBRERO_JULIO, anio);
        } else if (mes == MES_ENERO) {
            periodo = String.format(
                    FORMATO_PERIODO_AGOSTO_ENERO, anio - DESPLAZAMIENTO_ANIO, anio);
        } else {
            periodo = String.format(
                    FORMATO_PERIODO_AGOSTO_ENERO, anio, anio + DESPLAZAMIENTO_ANIO);
        }
        return periodo;
    }

    private void limpiarFormulario() {
        cmbEstudiante.setValue(null);
        cmbAreaClinica.setValue(null);
        dpFechaAsignacion.setValue(null);
        lblNotaCupo.setText("Nota: La asignación actualizará el historial de rotaciones del estudiante.");
    }

    private void cerrarVentana(ActionEvent evento) {
        Stage escenario = (Stage) ((Node) evento.getSource()).getScene().getWindow();
        escenario.close();
    }

    private int obtenerIdUsuarioEjecutor() {
        return (usuarioSesion != null && usuarioSesion.getIdUsuario() > 0)
                ? usuarioSesion.getIdUsuario()
                : ID_USUARIO_POR_DEFECTO;
    }    
    
}
