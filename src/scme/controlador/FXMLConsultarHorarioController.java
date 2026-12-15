/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import scme.dominio.GuardiaDM;
import scme.dominio.HorarioDM;
import scme.dominio.pojo.FilaHorarioSemanal;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.Horario;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.dao.GuardiaDAO;
import scme.modelo.dao.HorarioDAO;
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

    private static final int ID_INVALIDO = 0;
    private static final String CADENA_VACIA = "";
    private static final String SEPARADOR_GUION = " - ";
    private static final String SUFIJO_HORAS = " hrs";
    private static final String OPCION_TODOS_ESTADOS = "Todos";
    private static final String ESTATUS_PROGRAMADA = "Programada";
    private static final String ESTATUS_EN_CURSO = "En curso";
    private static final String ESTATUS_COMPLETADA = "Completada";
    private static final String ESTATUS_CANCELADA = "Cancelada";

    private static final String ATRIBUTO_FRANJA = "franjaHoraria";
    private static final String ATRIBUTO_LUNES = "lunes";
    private static final String ATRIBUTO_MARTES = "martes";
    private static final String ATRIBUTO_MIERCOLES = "miercoles";
    private static final String ATRIBUTO_JUEVES = "jueves";
    private static final String ATRIBUTO_VIERNES = "viernes";
    private static final String ATRIBUTO_SABADO = "sabado";
    private static final String ATRIBUTO_DOMINGO = "domingo";

    private static final String ATRIBUTO_AREA = "nombreArea";
    private static final String ATRIBUTO_FECHA_INICIO = "fechaInicio";
    private static final String ATRIBUTO_FECHA_FIN = "fechaFin";
    private static final String ATRIBUTO_ESTATUS = "estatus";

    @FXML
    private Label lblSubtitulo;
    @FXML
    private TabPane tabPaneHorarios;
    @FXML
    private Tab tabHorarioSemanal;
    @FXML
    private Tab tabGuardias;

    @FXML
    private TableView<FilaHorarioSemanal> tblHorarioSemanal;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colFranjaHoraria;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colLunes;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colMartes;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colMiercoles;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colJueves;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colViernes;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colSabado;
    @FXML
    private TableColumn<FilaHorarioSemanal, String> colDomingo;

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroEstado;
    @FXML
    private TableView<Guardia> tblGuardias;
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
    @FXML
    private Label lblTotalHorasGuardias;

    private HorarioDM horarioDM;
    private GuardiaDM guardiaDM;
    private Usuario usuarioSesion;
    private boolean modoEstudiante;
    private List<Guardia> listaCompletaGuardias;
    private ObservableList<FilaHorarioSemanal> filasHorarioSemanal;
    private ObservableList<Guardia> guardiasVisibles;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        horarioDM = new HorarioDM(new HorarioDAO());
        guardiaDM = new GuardiaDM(new GuardiaDAO());
        listaCompletaGuardias = new ArrayList<Guardia>();
        filasHorarioSemanal = FXCollections.observableArrayList();
        guardiasVisibles = FXCollections.observableArrayList();

        configurarTablaHorarioSemanal();
        configurarTablaGuardias();
        cargarCatalogoEstados();
    }

    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
        this.modoEstudiante = usuarioSesion != null
                && usuarioSesion.getIdRol() == Rol.ESTUDIANTE.getIdRol();

        configurarVisibilidadSegunRol();
        cargarDatosSegunRol();
    }

    @FXML
    private void handleBotonFiltrar(ActionEvent evento) {
        aplicarFiltrosGuardias();
    }

    @FXML
    private void handleBotonRegresar(ActionEvent evento) {
        Stage escenario = (Stage) ((Node) evento.getSource()).getScene().getWindow();
        escenario.close();
    }

    private void configurarVisibilidadSegunRol() {
        txtBuscar.setVisible(!modoEstudiante);
        txtBuscar.setManaged(!modoEstudiante);
        colEstudiante.setVisible(!modoEstudiante);

        if (modoEstudiante) {
            lblSubtitulo.setText("Consulta tus actividades académicas, rotaciones semanales y guardias asignadas.");
        } else {
            lblSubtitulo.setText("Visualice los turnos clínicos y guardias programadas por estudiante o área.");
            tabPaneHorarios.getTabs().remove(tabHorarioSemanal);
        }
    }

    private void cargarDatosSegunRol() {
        try {
            if (modoEstudiante) {
                int idEstudiante = horarioDM.obtenerIdEstudiantePorUsuario(
                        usuarioSesion.getIdUsuario());
                if (idEstudiante > ID_INVALIDO) {
                    List<Horario> horarios = horarioDM.obtenerHorariosRegulares(idEstudiante);
                    filasHorarioSemanal.setAll(construirMatrizSemanal(horarios));

                    listaCompletaGuardias = horarioDM.obtenerGuardiasProgramadas(
                            idEstudiante, OPCION_TODOS_ESTADOS);
                    aplicarFiltrosGuardias();
                }
            } else {
                listaCompletaGuardias = guardiaDM.obtenerGuardiasRegistradas();
                aplicarFiltrosGuardias();
            }
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al consultar el horario y las guardias clínicas.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private List<FilaHorarioSemanal> construirMatrizSemanal(List<Horario> horarios) {
        Map<String, FilaHorarioSemanal> filasPorFranja =
                new LinkedHashMap<String, FilaHorarioSemanal>();

        for (Horario horario : horarios) {
            String franja = horario.getHoraInicio() + SEPARADOR_GUION + horario.getHoraFin();
            FilaHorarioSemanal fila = filasPorFranja.get(franja);
            if (fila == null) {
                fila = new FilaHorarioSemanal(franja);
                filasPorFranja.put(franja, fila);
            }
            fila.asignarActividadPorDia(horario.getDiaSemana(), horario.getNombreArea());
        }

        return new ArrayList<FilaHorarioSemanal>(filasPorFranja.values());
    }

    private void configurarTablaHorarioSemanal() {
        colFranjaHoraria.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_FRANJA));
        colLunes.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_LUNES));
        colMartes.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_MARTES));
        colMiercoles.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_MIERCOLES));
        colJueves.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_JUEVES));
        colViernes.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_VIERNES));
        colSabado.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_SABADO));
        colDomingo.setCellValueFactory(
                new PropertyValueFactory<FilaHorarioSemanal, String>(ATRIBUTO_DOMINGO));

        tblHorarioSemanal.setPlaceholder(
                new Label(ConstantesMensajesSistema.SIN_HORARIOS_REGISTRADOS));
        tblHorarioSemanal.setItems(filasHorarioSemanal);
    }

    private void configurarTablaGuardias() {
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

        tblGuardias.setPlaceholder(new Label(ConstantesMensajesSistema.SIN_GUARDIAS_REGISTRADAS));
        tblGuardias.setItems(guardiasVisibles);
    }

    private void cargarCatalogoEstados() {
        cmbFiltroEstado.setItems(FXCollections.observableArrayList(
                OPCION_TODOS_ESTADOS,
                ESTATUS_PROGRAMADA,
                ESTATUS_EN_CURSO,
                ESTATUS_COMPLETADA,
                ESTATUS_CANCELADA));
        cmbFiltroEstado.setValue(OPCION_TODOS_ESTADOS);
        cmbFiltroEstado.valueProperty().addListener(
                (observable, anterior, actual) -> aplicarFiltrosGuardias());
    }

    private void aplicarFiltrosGuardias() {
        String textoBusqueda = (!modoEstudiante && Utilidades.esTextoValido(txtBuscar.getText()))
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
        int totalHoras = horarioDM.calcularTotalHorasGuardias(filtradas);
        lblTotalHorasGuardias.setText(totalHoras + SUFIJO_HORAS);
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