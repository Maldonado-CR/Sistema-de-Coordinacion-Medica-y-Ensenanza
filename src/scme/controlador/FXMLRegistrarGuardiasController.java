/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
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
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.GuardiaDM;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.OperacionResultado;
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
public class FXMLRegistrarGuardiasController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLRegistrarGuardiasController.class.getName());

    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int MINUTOS_POR_HORA = 60;
    private static final double MINUTOS_POR_HORA_DECIMAL = 60.0;

    private static final String CADENA_VACIA = "";
    private static final String ESPACIO = " ";
    private static final String SEPARADOR_GUION = " - ";
    private static final String PATRON_HORA_VEINTICUATRO = "HH:mm";
    private static final String PATRON_FECHA_HORA_SQL = "yyyy-MM-dd HH:mm:ss";
    private static final String TEXTO_HORAS_CERO = "0 hrs";
    private static final String FORMATO_HORAS_ENTERAS = "%d hrs";
    private static final String FORMATO_HORAS_DECIMALES = "%.1f hrs";

    private static final DateTimeFormatter FORMATEADOR_HORA =
            DateTimeFormatter.ofPattern(PATRON_HORA_VEINTICUATRO);
    private static final DateTimeFormatter FORMATEADOR_SQL =
            DateTimeFormatter.ofPattern(PATRON_FECHA_HORA_SQL);

    @FXML
    private ComboBox<Estudiante> cmbEstudiante;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private TextField txtHoraInicio;
    @FXML
    private DatePicker dpFechaFin;
    @FXML
    private TextField txtHoraFin;
    @FXML
    private Label lblHorasCalculadas;

    private GuardiaDM guardiaDM;
    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        guardiaDM = new GuardiaDM(new GuardiaDAO());
        configurarComboEstudiantes();
        configurarListenersCalculoHoras();
        cargarEstudiantesConAreaVigente();
    }

    /**
     * Recibe los datos del coordinador autenticado que programa la guardia.
     *
     * @param usuarioSesion Usuario en sesión.
     */
    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleBotonRegistrarGuardia(ActionEvent evento) {
        if (!validarCamposObligatorios()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_GUARDIA,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_GUARDIA,
                    Alert.AlertType.WARNING);
        } else {
            LocalTime horaInicio = parsearHora(txtHoraInicio.getText());
            LocalTime horaFin = parsearHora(txtHoraFin.getText());

            if (horaInicio == null || horaFin == null) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_GUARDIA,
                        ConstantesMensajesSistema.FORMATO_HORA_INVALIDO,
                        Alert.AlertType.WARNING);
            } else {
                LocalDateTime inicio = LocalDateTime.of(dpFechaInicio.getValue(), horaInicio);
                LocalDateTime fin = LocalDateTime.of(dpFechaFin.getValue(), horaFin);

                if (!fin.isAfter(inicio)) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_GUARDIA,
                            ConstantesMensajesSistema.RANGO_FECHA_HORA_GUARDIA_INVALIDO,
                            Alert.AlertType.WARNING);
                } else {
                    registrarGuardiaEnServidor(evento, inicio, fin);
                }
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

    private void configurarListenersCalculoHoras() {
        dpFechaInicio.valueProperty().addListener(
                (observable, anterior, actual) -> actualizarCalculoHoras());
        dpFechaFin.valueProperty().addListener(
                (observable, anterior, actual) -> actualizarCalculoHoras());
        txtHoraInicio.textProperty().addListener(
                (observable, anterior, actual) -> actualizarCalculoHoras());
        txtHoraFin.textProperty().addListener(
                (observable, anterior, actual) -> actualizarCalculoHoras());
    }

    private void cargarEstudiantesConAreaVigente() {
        try {
            List<Estudiante> estudiantes = guardiaDM.obtenerEstudiantesConAreaVigente();
            cmbEstudiante.setItems(FXCollections.observableArrayList(estudiantes));
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al cargar estudiantes con área vigente.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void registrarGuardiaEnServidor(
            ActionEvent evento, LocalDateTime inicio, LocalDateTime fin) {
        Estudiante estudianteSeleccionado = cmbEstudiante.getValue();
        long minutosTotales = ChronoUnit.MINUTES.between(inicio, fin);
        int horasProgramadas = (int) Math.round(minutosTotales / MINUTOS_POR_HORA_DECIMAL);

        Guardia nuevaGuardia = new Guardia();
        nuevaGuardia.setIdEstudiante(estudianteSeleccionado.getIdEstudiante());
        nuevaGuardia.setFechaInicio(inicio.format(FORMATEADOR_SQL));
        nuevaGuardia.setFechaFin(fin.format(FORMATEADOR_SQL));
        nuevaGuardia.setHorasProgramadas(horasProgramadas);

        try {
            OperacionResultado resultado = guardiaDM.registrarGuardia(
                    nuevaGuardia, obtenerIdUsuarioEjecutor());

            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_GUARDIA,
                        resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_REGISTRO_GUARDIA,
                        resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                limpiarFormulario();
                cerrarVentana(evento);
            }
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error de base de datos al registrar la guardia clínica.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void actualizarCalculoHoras() {
        LocalDate fechaInicio = dpFechaInicio.getValue();
        LocalDate fechaFin = dpFechaFin.getValue();
        LocalTime horaInicio = parsearHora(txtHoraInicio.getText());
        LocalTime horaFin = parsearHora(txtHoraFin.getText());

        if (fechaInicio == null || fechaFin == null || horaInicio == null || horaFin == null) {
            lblHorasCalculadas.setText(TEXTO_HORAS_CERO);
        } else {
            LocalDateTime inicio = LocalDateTime.of(fechaInicio, horaInicio);
            LocalDateTime fin = LocalDateTime.of(fechaFin, horaFin);

            if (!fin.isAfter(inicio)) {
                lblHorasCalculadas.setText(TEXTO_HORAS_CERO);
            } else {
                long minutos = ChronoUnit.MINUTES.between(inicio, fin);
                if (minutos % MINUTOS_POR_HORA == 0) {
                    lblHorasCalculadas.setText(String.format(
                            FORMATO_HORAS_ENTERAS, minutos / MINUTOS_POR_HORA));
                } else {
                    lblHorasCalculadas.setText(String.format(
                            FORMATO_HORAS_DECIMALES, minutos / MINUTOS_POR_HORA_DECIMAL));
                }
            }
        }
    }

    private boolean validarCamposObligatorios() {
        return cmbEstudiante.getValue() != null
                && dpFechaInicio.getValue() != null
                && dpFechaFin.getValue() != null
                && Utilidades.esTextoValido(txtHoraInicio.getText())
                && Utilidades.esTextoValido(txtHoraFin.getText());
    }

    private LocalTime parsearHora(String textoHora) {
        LocalTime hora = null;
        if (Utilidades.esTextoValido(textoHora)) {
            try {
                hora = LocalTime.parse(textoHora.trim(), FORMATEADOR_HORA);
            } catch (DateTimeParseException excepcion) {
                BITACORA.log(Level.FINEST,
                        "Texto aún no coincide con el formato HH:mm.", excepcion);
            }
        }
        return hora;
    }

    private String formatearEstudiante(Estudiante estudiante) {
        String apellidoMaterno = Utilidades.esTextoValido(estudiante.getApellidoMaterno())
                ? ESPACIO + estudiante.getApellidoMaterno().trim()
                : CADENA_VACIA;
        return estudiante.getMatricula() + SEPARADOR_GUION
                + estudiante.getNombre() + ESPACIO + estudiante.getApellidoPaterno()
                + apellidoMaterno;
    }

    private void limpiarFormulario() {
        cmbEstudiante.setValue(null);
        dpFechaInicio.setValue(null);
        txtHoraInicio.clear();
        dpFechaFin.setValue(null);
        txtHoraFin.clear();
        lblHorasCalculadas.setText(TEXTO_HORAS_CERO);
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
