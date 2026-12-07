/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import scme.dominio.GuardiaDM;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.Usuario;
import scme.modelo.dao.GuardiaDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLConsultarHorarioController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLConsultarHorarioController.class.getName());

    private static final String CADENA_VACIA = "";
    private static final String SEPARADOR_GUION = " - ";
    private static final String SUFIJO_HORAS = " hrs";
    private static final String OPCION_TODOS_ESTADOS = "Todos";
    private static final String ESTATUS_PROGRAMADA = "Programada";
    private static final String ESTATUS_CUMPLIDA = "Cumplida";
    private static final String ESTATUS_CANCELADA = "Cancelada";

    private static final String ATRIBUTO_AREA = "nombreArea";
    private static final String ATRIBUTO_FECHA_INICIO = "fechaInicio";
    private static final String ATRIBUTO_FECHA_FIN = "fechaFin";
    private static final String ATRIBUTO_ESTATUS = "estatus";

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroEstado;
    @FXML
    private TableView<Guardia> tblHorarios;
    @FXML
    private TableColumn<Guardia, String> colEstudiante;
    @FXML
    private TableColumn<Guardia, String> colArea;
    @FXML
    private TableColumn<Guardia, String> colFechaInicio;
    @FXML
    private TableColumn<Guardia, String> colFechaFin;
    @FXML
    private TableColumn<Guardia, String> colHoras;
    @FXML
    private TableColumn<Guardia, String> colEstado;

    private GuardiaDM guardiaDM;
    private Usuario usuarioSesion;
    private List<Guardia> listaCompletaGuardias;
    private ObservableList<Guardia> guardiasVisibles;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        guardiaDM = new GuardiaDM(new GuardiaDAO());
        listaCompletaGuardias = new ArrayList<Guardia>();
        guardiasVisibles = FXCollections.observableArrayList();

        configurarTablaHorarios();
        cargarCatalogoEstados();
        cargarGuardiasRegistradas();
    }

    /**
     * Recibe los datos del usuario autenticado en la sesión actual.
     *
     * @param usuarioSesion Usuario en sesión.
     */
    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleBotonFiltrar(ActionEvent evento) {
        aplicarFiltros();
    }

    @FXML
    private void handleBotonRegresar(ActionEvent evento) {
        Stage escenario = (Stage) ((Node) evento.getSource()).getScene().getWindow();
        escenario.close();
    }

    private void configurarTablaHorarios() {
        colEstudiante.setCellValueFactory(celda -> new SimpleStringProperty(
                formatearEstudiante(celda.getValue())));
        colArea.setCellValueFactory(new PropertyValueFactory<Guardia, String>(ATRIBUTO_AREA));
        colFechaInicio.setCellValueFactory(
                new PropertyValueFactory<Guardia, String>(ATRIBUTO_FECHA_INICIO));
        colFechaFin.setCellValueFactory(
                new PropertyValueFactory<Guardia, String>(ATRIBUTO_FECHA_FIN));
        colHoras.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getHorasProgramadas() + SUFIJO_HORAS));
        colEstado.setCellValueFactory(new PropertyValueFactory<Guardia, String>(ATRIBUTO_ESTATUS));

        tblHorarios.setPlaceholder(new Label(ConstantesMensajesSistema.SIN_GUARDIAS_REGISTRADAS));
        tblHorarios.setItems(guardiasVisibles);
    }

    private void cargarCatalogoEstados() {
        cmbFiltroEstado.setItems(FXCollections.observableArrayList(
                OPCION_TODOS_ESTADOS,
                ESTATUS_PROGRAMADA,
                ESTATUS_CUMPLIDA,
                ESTATUS_CANCELADA));
        cmbFiltroEstado.setValue(OPCION_TODOS_ESTADOS);
        cmbFiltroEstado.valueProperty().addListener(
                (observable, anterior, actual) -> aplicarFiltros());
    }

    private void cargarGuardiasRegistradas() {
        try {
            listaCompletaGuardias = guardiaDM.obtenerGuardiasRegistradas();
            guardiasVisibles.setAll(listaCompletaGuardias);
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al consultar el listado de horarios y guardias.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void aplicarFiltros() {
        String textoBusqueda = Utilidades.esTextoValido(txtBuscar.getText())
                ? txtBuscar.getText().trim().toLowerCase(Locale.ROOT)
                : CADENA_VACIA;
        String estadoSeleccionado = cmbFiltroEstado.getValue();

        List<Guardia> filtradas = new ArrayList<Guardia>();
        for (Guardia guardia : listaCompletaGuardias) {
            if (coincideConTexto(guardia, textoBusqueda)
                    && coincideConEstado(guardia, estadoSeleccionado)) {
                filtradas.add(guardia);
            }
        }
        guardiasVisibles.setAll(filtradas);
    }

    private boolean coincideConTexto(Guardia guardia, String textoBusqueda) {
        if (textoBusqueda.isEmpty()) {
            return true;
        }
        String matricula = guardia.getMatriculaEstudiante() != null
                ? guardia.getMatriculaEstudiante().toLowerCase(Locale.ROOT)
                : CADENA_VACIA;
        String nombre = guardia.getNombreEstudiante() != null
                ? guardia.getNombreEstudiante().toLowerCase(Locale.ROOT)
                : CADENA_VACIA;
        return matricula.contains(textoBusqueda) || nombre.contains(textoBusqueda);
    }

    private boolean coincideConEstado(Guardia guardia, String estadoSeleccionado) {
        if (estadoSeleccionado == null
                || OPCION_TODOS_ESTADOS.equalsIgnoreCase(estadoSeleccionado)) {
            return true;
        }
        return guardia.getEstatus() != null
                && estadoSeleccionado.equalsIgnoreCase(guardia.getEstatus().trim());
    }

    private String formatearEstudiante(Guardia guardia) {
        String matricula = guardia.getMatriculaEstudiante() != null
                ? guardia.getMatriculaEstudiante()
                : CADENA_VACIA;
        String nombre = guardia.getNombreEstudiante() != null
                ? guardia.getNombreEstudiante()
                : CADENA_VACIA;
        return matricula + SEPARADOR_GUION + nombre;
    }
}
