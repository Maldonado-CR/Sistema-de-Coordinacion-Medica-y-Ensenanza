/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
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
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.GuardiaDM;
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
public class FXMLModificarGuardiasController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLModificarGuardiasController.class.getName());

    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int INDICE_INICIO_CADENA = 0;
    private static final int LONGITUD_FECHA_HORA_SIN_SEGUNDOS = 16;
    private static final double MINUTOS_POR_HORA_DECIMAL = 60.0;
    private static final char SEPARADOR_MILISEGUNDOS = '.';

    private static final String PATRON_HORA_VEINTICUATRO = "HH:mm";
    private static final String PATRON_FECHA_HORA_SIN_SEGUNDOS = "yyyy-MM-dd HH:mm";
    private static final String PATRON_FECHA_HORA_SQL = "yyyy-MM-dd HH:mm:ss";

    private static final String ESTATUS_PROGRAMADA = "Programada";
    private static final String ESTATUS_COMPLETADA = "Completada";
    private static final String ESTATUS_CANCELADA = "Cancelada";
    private static final String ESTATUS_INASISTENCIA = "Inasistencia";

    private static final DateTimeFormatter FORMATEADOR_HORA =
            DateTimeFormatter.ofPattern(PATRON_HORA_VEINTICUATRO);
    private static final DateTimeFormatter FORMATEADOR_ENTRADA_CORTA =
            DateTimeFormatter.ofPattern(PATRON_FECHA_HORA_SIN_SEGUNDOS);
    private static final DateTimeFormatter FORMATEADOR_SQL =
            DateTimeFormatter.ofPattern(PATRON_FECHA_HORA_SQL);

    @FXML
    private ComboBox<Guardia> cmbGuardiaExistente;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private TextField txtHoraInicio;
    @FXML
    private DatePicker dpFechaFin;
    @FXML
    private TextField txtHoraFin;
    @FXML
    private ComboBox<String> cmbEstadoGuardia;

    private GuardiaDM guardiaDM;
    private Usuario usuarioSesion;
    private Guardia guardiaSeleccionada;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        guardiaDM = new GuardiaDM(new GuardiaDAO());
        cargarCatalogoEstados();
        cargarGuardiasRegistradas();
        habilitarFormularioEdicion(false);
    }

    /**
     * Recibe los datos del coordinador autenticado que modifica la guardia.
     *
     * @param usuarioSesion Usuario en sesión.
     */
    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleSeleccionGuardia(ActionEvent evento) {
        Guardia seleccionada = cmbGuardiaExistente.getValue();
        if (seleccionada == null) {
            limpiarCamposEdicion();
            habilitarFormularioEdicion(false);
        } else {
            guardiaSeleccionada = seleccionada;
            cargarDatosGuardiaEnFormulario(seleccionada);
            habilitarFormularioEdicion(true);
        }
    }

    @FXML
    private void handleBotonGuardarCambios(ActionEvent evento) {
        if (guardiaSeleccionada == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_GUARDIA,
                    ConstantesMensajesSistema.SELECCIONAR_GUARDIA_MODIFICAR,
                    Alert.AlertType.WARNING);
        } else if (!validarCamposObligatorios()) {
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
                    guardarCambiosGuardia(evento, inicio, fin);
                }
            }
        }
    }

    @FXML
    private void handleBotonCancelar(ActionEvent evento) {
        limpiarTodoElFormulario();
        cerrarVentana(evento);
    }

    private void cargarCatalogoEstados() {
        cmbEstadoGuardia.setItems(FXCollections.observableArrayList(
                ESTATUS_PROGRAMADA,
                ESTATUS_COMPLETADA,
                ESTATUS_CANCELADA,
                ESTATUS_INASISTENCIA));
    }

    private void cargarGuardiasRegistradas() {
        try {
            List<Guardia> guardias = guardiaDM.obtenerGuardiasRegistradas();
            cmbGuardiaExistente.setItems(FXCollections.observableArrayList(guardias));
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al cargar las guardias registradas para edición.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarDatosGuardiaEnFormulario(Guardia guardia) {
        LocalDateTime fechaHoraInicio = parsearFechaHoraSql(guardia.getFechaInicio());
        LocalDateTime fechaHoraFin = parsearFechaHoraSql(guardia.getFechaFin());

        if (fechaHoraInicio != null) {
            dpFechaInicio.setValue(fechaHoraInicio.toLocalDate());
            txtHoraInicio.setText(fechaHoraInicio.toLocalTime().format(FORMATEADOR_HORA));
        } else {
            dpFechaInicio.setValue(null);
            txtHoraInicio.clear();
        }

        if (fechaHoraFin != null) {
            dpFechaFin.setValue(fechaHoraFin.toLocalDate());
            txtHoraFin.setText(fechaHoraFin.toLocalTime().format(FORMATEADOR_HORA));
        } else {
            dpFechaFin.setValue(null);
            txtHoraFin.clear();
        }

        cmbEstadoGuardia.setValue(guardia.getEstatus());
    }

    private void guardarCambiosGuardia(
            ActionEvent evento, LocalDateTime inicio, LocalDateTime fin) {
        long minutosTotales = ChronoUnit.MINUTES.between(inicio, fin);
        int horasProgramadas = (int) Math.round(minutosTotales / MINUTOS_POR_HORA_DECIMAL);

        guardiaSeleccionada.setFechaInicio(inicio.format(FORMATEADOR_SQL));
        guardiaSeleccionada.setFechaFin(fin.format(FORMATEADOR_SQL));
        guardiaSeleccionada.setHorasProgramadas(horasProgramadas);
        guardiaSeleccionada.setEstatus(cmbEstadoGuardia.getValue());

        try {
            OperacionResultado resultado = guardiaDM.modificarGuardia(
                    guardiaSeleccionada, obtenerIdUsuarioEjecutor());

            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_GUARDIA,
                        resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_MODIFICACION_GUARDIA,
                        resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                limpiarTodoElFormulario();
                cerrarVentana(evento);
            }
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error de base de datos al modificar la guardia clínica.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private boolean validarCamposObligatorios() {
        return dpFechaInicio.getValue() != null
                && dpFechaFin.getValue() != null
                && Utilidades.esTextoValido(txtHoraInicio.getText())
                && Utilidades.esTextoValido(txtHoraFin.getText())
                && cmbEstadoGuardia.getValue() != null;
    }

    private LocalTime parsearHora(String textoHora) {
        LocalTime hora = null;
        if (Utilidades.esTextoValido(textoHora)) {
            try {
                hora = LocalTime.parse(textoHora.trim(), FORMATEADOR_HORA);
            } catch (DateTimeParseException excepcion) {
                BITACORA.log(Level.FINEST,
                        "Formato de hora inválido en modificación de guardia.", excepcion);
            }
        }
        return hora;
    }

    private LocalDateTime parsearFechaHoraSql(String textoFechaHora) {
        LocalDateTime fechaHora = null;
        if (Utilidades.esTextoValido(textoFechaHora)) {
            String valorLimpio = textoFechaHora.trim();
            int indicePunto = valorLimpio.indexOf(SEPARADOR_MILISEGUNDOS);
            if (indicePunto > INDICE_INICIO_CADENA) {
                valorLimpio = valorLimpio.substring(INDICE_INICIO_CADENA, indicePunto);
            }
            try {
                if (valorLimpio.length() == LONGITUD_FECHA_HORA_SIN_SEGUNDOS) {
                    fechaHora = LocalDateTime.parse(valorLimpio, FORMATEADOR_ENTRADA_CORTA);
                } else {
                    fechaHora = LocalDateTime.parse(valorLimpio, FORMATEADOR_SQL);
                }
            } catch (DateTimeParseException excepcion) {
                BITACORA.log(Level.WARNING,
                        "No se pudo interpretar la fecha de la guardia: " + textoFechaHora,
                        excepcion);
            }
        }
        return fechaHora;
    }

    private void habilitarFormularioEdicion(boolean habilitado) {
        dpFechaInicio.setDisable(!habilitado);
        txtHoraInicio.setDisable(!habilitado);
        dpFechaFin.setDisable(!habilitado);
        txtHoraFin.setDisable(!habilitado);
        cmbEstadoGuardia.setDisable(!habilitado);
    }

    private void limpiarCamposEdicion() {
        guardiaSeleccionada = null;
        dpFechaInicio.setValue(null);
        txtHoraInicio.clear();
        dpFechaFin.setValue(null);
        txtHoraFin.clear();
        cmbEstadoGuardia.setValue(null);
    }

    private void limpiarTodoElFormulario() {
        limpiarCamposEdicion();
        cmbGuardiaExistente.setValue(null);
        habilitarFormularioEdicion(false);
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
