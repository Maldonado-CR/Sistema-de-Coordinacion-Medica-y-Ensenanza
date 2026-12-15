/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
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
import scme.dominio.CursoDM;
import scme.dominio.pojo.Curso;
import scme.dominio.pojo.HorarioCurso;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.modelo.dao.CursoDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import static scme.utilidades.ConstantesMensajesSistema.MENSAJE_BLOQUE_EMPALMADO;
import static scme.utilidades.ConstantesMensajesSistema.MENSAJE_SELECCIONAR_BLOQUE;
import static scme.utilidades.ConstantesMensajesSistema.MENSAJE_SELECCIONAR_FILA_QUITAR;
import static scme.utilidades.ConstantesMensajesSistema.PLACEHOLDER_TABLA_HORARIOS;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLRegistrarCursoController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLRegistrarCursoController.class.getName());

    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int CUPO_MINIMO_VALIDO = 1;
    private static final int HORA_INICIO_JORNADA = 7;
    private static final int HORA_FIN_JORNADA = 21;
    private static final String FORMATO_HORA = "%02d:00";
    private static final String ESTADO_ACTIVO = "Activo";
    private static final String ESTADO_INACTIVO = "Inactivo";
    private static final String PERIODO_2026_1 = "Febrero 2026 - Julio 2026";
    private static final String PERIODO_2026_2 = "Agosto 2026 - Enero 2027";
    private static final String PERIODO_2027_1 = "Febrero 2027 - Julio 2027";

    private static final String ATRIBUTO_DIA = "diaSemana";
    private static final String ATRIBUTO_HORA_INICIO = "horaInicio";
    private static final String ATRIBUTO_HORA_FIN = "horaFin";

    @FXML
    private TextField txtNombreCurso;
    @FXML
    private ComboBox<String> cmbPeriodo;
    @FXML
    private TextField txtCupoMaximo;
    @FXML
    private ComboBox<String> cmbDiaSemana;
    @FXML
    private ComboBox<String> cmbHoraInicio;
    @FXML
    private ComboBox<String> cmbHoraFin;
    @FXML
    private TableView<HorarioCurso> tblHorariosCurso;
    @FXML
    private TableColumn<HorarioCurso, String> colDia;
    @FXML
    private TableColumn<HorarioCurso, String> colHoraInicio;
    @FXML
    private TableColumn<HorarioCurso, String> colHoraFin;
    @FXML
    private ComboBox<String> cmbEstado;

    private CursoDM cursoDM;
    private Usuario usuarioSesion;
    private ObservableList<HorarioCurso> bloquesHorario;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cursoDM = new CursoDM(new CursoDAO());
        bloquesHorario = FXCollections.observableArrayList();
        configurarTablaHorarios();
        cargarCatalogosFormulario();
    }

    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleBotonAgregarHorario(ActionEvent evento) {
        String dia = cmbDiaSemana.getValue();
        String inicioTexto = cmbHoraInicio.getValue();
        String finTexto = cmbHoraFin.getValue();

        if (dia == null || inicioTexto == null || finTexto == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                    MENSAJE_SELECCIONAR_BLOQUE,
                    Alert.AlertType.WARNING);
        } else {
            LocalTime inicio = LocalTime.parse(inicioTexto);
            LocalTime fin = LocalTime.parse(finTexto);

            if (!fin.isAfter(inicio)) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                        ConstantesMensajesSistema.RANGO_HORA_CURSO_INVALIDO,
                        Alert.AlertType.WARNING);
            } else if (existeTraslapeEnTabla(dia, inicio, fin)) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                        MENSAJE_BLOQUE_EMPALMADO,
                        Alert.AlertType.WARNING);
            } else {
                bloquesHorario.add(new HorarioCurso(dia, inicioTexto, finTexto));
                cmbDiaSemana.setValue(null);
                cmbHoraInicio.setValue(null);
                cmbHoraFin.setValue(null);
            }
        }
    }

    @FXML
    private void handleBotonQuitarHorario(ActionEvent evento) {
        HorarioCurso seleccionado = tblHorariosCurso.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                    MENSAJE_SELECCIONAR_FILA_QUITAR,
                    Alert.AlertType.WARNING);
        } else {
            bloquesHorario.remove(seleccionado);
        }
    }

    @FXML
    private void handleBotonRegistrarCurso(ActionEvent evento) {
        if (!validarCamposObligatorios()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_CURSO,
                    Alert.AlertType.WARNING);
        } else if (bloquesHorario.isEmpty()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                    ConstantesMensajesSistema.DIAS_CURSO_OBLIGATORIOS,
                    Alert.AlertType.WARNING);
        } else {
            Integer cupoMaximo = obtenerCupoMaximoValido();
            if (cupoMaximo == null) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                        ConstantesMensajesSistema.CUPO_CURSO_INVALIDO,
                        Alert.AlertType.WARNING);
            } else {
                registrarCursoEnServidor(evento, cupoMaximo);
            }
        }
    }

    @FXML
    private void handleBotonCancelar(ActionEvent evento) {
        limpiarFormulario();
        cerrarVentana(evento);
    }

    private void configurarTablaHorarios() {
        colDia.setCellValueFactory(new PropertyValueFactory<HorarioCurso, String>(ATRIBUTO_DIA));
        colHoraInicio.setCellValueFactory(
                new PropertyValueFactory<HorarioCurso, String>(ATRIBUTO_HORA_INICIO));
        colHoraFin.setCellValueFactory(
                new PropertyValueFactory<HorarioCurso, String>(ATRIBUTO_HORA_FIN));
        tblHorariosCurso.setPlaceholder(new Label(PLACEHOLDER_TABLA_HORARIOS));
        tblHorariosCurso.setItems(bloquesHorario);
    }

    private void cargarCatalogosFormulario() {
        cmbPeriodo.setItems(FXCollections.observableArrayList(
                PERIODO_2026_1, PERIODO_2026_2, PERIODO_2027_1));
        cmbDiaSemana.setItems(FXCollections.observableArrayList(
                "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb"));
        cmbEstado.setItems(FXCollections.observableArrayList(
                ESTADO_ACTIVO, ESTADO_INACTIVO));

        List<String> horasInicio = new ArrayList<String>();
        for (int hora = HORA_INICIO_JORNADA; hora < HORA_FIN_JORNADA; hora++) {
            horasInicio.add(String.format(FORMATO_HORA, hora));
        }

        List<String> horasFin = new ArrayList<String>();
        for (int hora = HORA_INICIO_JORNADA + 1; hora <= HORA_FIN_JORNADA; hora++) {
            horasFin.add(String.format(FORMATO_HORA, hora));
        }

        cmbHoraInicio.setItems(FXCollections.observableArrayList(horasInicio));
        cmbHoraFin.setItems(FXCollections.observableArrayList(horasFin));
    }

    private boolean existeTraslapeEnTabla(String dia, LocalTime inicioNuevo, LocalTime finNuevo) {
        for (HorarioCurso existente : bloquesHorario) {
            if (existente.getDiaSemana().equalsIgnoreCase(dia)) {
                LocalTime inicioExistente = LocalTime.parse(existente.getHoraInicio());
                LocalTime finExistente = LocalTime.parse(existente.getHoraFin());
                if (inicioNuevo.isBefore(finExistente) && finNuevo.isAfter(inicioExistente)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean validarCamposObligatorios() {
        return Utilidades.esTextoValido(txtNombreCurso.getText())
                && cmbPeriodo.getValue() != null
                && Utilidades.esTextoValido(txtCupoMaximo.getText())
                && cmbEstado.getValue() != null;
    }

    private Integer obtenerCupoMaximoValido() {
        Integer cupo = null;
        try {
            int valorIngresado = Integer.parseInt(txtCupoMaximo.getText().trim());
            if (valorIngresado >= CUPO_MINIMO_VALIDO) {
                cupo = valorIngresado;
            }
        } catch (NumberFormatException excepcion) {
            BITACORA.log(Level.FINE,
                    "Formato numérico inválido en el campo de cupo máximo.", excepcion);
        }
        return cupo;
    }

    private void registrarCursoEnServidor(ActionEvent evento, int cupoMaximo) {
        Curso nuevoCurso = new Curso();
        nuevoCurso.setNombreCurso(txtNombreCurso.getText().trim());
        nuevoCurso.setPeriodo(cmbPeriodo.getValue());
        nuevoCurso.setHorarios(new ArrayList<HorarioCurso>(bloquesHorario));
        nuevoCurso.setCupoMaximo(cupoMaximo);
        nuevoCurso.setEstatus(cmbEstado.getValue());

        try {
            OperacionResultado resultado = cursoDM.registrarCurso(
                    nuevoCurso, obtenerIdUsuarioEjecutor());

            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                        resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_REGISTRO_CURSO,
                        resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                limpiarFormulario();
                cerrarVentana(evento);
            }
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error de base de datos al registrar el curso.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void limpiarFormulario() {
        txtNombreCurso.clear();
        cmbPeriodo.setValue(null);
        txtCupoMaximo.clear();
        cmbDiaSemana.setValue(null);
        cmbHoraInicio.setValue(null);
        cmbHoraFin.setValue(null);
        bloquesHorario.clear();
        cmbEstado.setValue(null);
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