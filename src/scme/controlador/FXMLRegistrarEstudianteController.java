/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.security.SecureRandom;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.EstudianteDM;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.dominio.pojo.enumeraciones.TipoEstudianteEnum;
import scme.modelo.dao.EstudianteDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.modelo.servicio.ServicioCorreo;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLRegistrarEstudianteController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(FXMLRegistrarEstudianteController.class.getName());
    private static final int LONGITUD_CONTRASENA_TEMPORAL = 12;
    private static final String CARACTERES_CONTRASENA
            = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    @FXML
    private TextField txtMatricula;
    @FXML
    private ComboBox<TipoEstudianteEnum> cmbTipoEstudiante;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidoPaterno;
    @FXML
    private TextField txtApellidoMaterno;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtUniversidad;
    @FXML
    private DatePicker dtpFechaInicio;
    @FXML
    private DatePicker dtpFechaFin;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardarDatos;

    private EstudianteDM estudianteDM;

    /**
     * Initializes the controller class.
     */
   @Override
    public void initialize(URL url, ResourceBundle rb) {
        estudianteDM = new EstudianteDM(new EstudianteDAO());
        cmbTipoEstudiante.setItems(
                FXCollections.observableArrayList(TipoEstudianteEnum.values()));
    }

    @FXML
    private void manejarBotonGuardarDatos(ActionEvent evento) {
        Usuario usuario = construirUsuario();
        Estudiante estudiante = construirEstudiante();
        String contrasenaTemporal = generarContrasenaTemporal();

        try {
            OperacionResultado resultado = estudianteDM.registrarEstudiante(
                    usuario, estudiante, contrasenaTemporal);

            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                        resultado.getMensaje(),
                        Alert.AlertType.WARNING);
            } else {
                String nombreCompleto = construirNombreCompleto(usuario);
                ServicioCorreo.enviarCorreoBienvenida(
                        usuario.getCorreo(),
                        nombreCompleto,
                        Rol.ESTUDIANTE.toString(),
                        contrasenaTemporal);

                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_REGISTRO_ESTUDIANTE,
                        resultado.getMensaje(),
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
            }
        } catch (BaseDatosException excepcion) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_REGISTRO_ESTUDIANTE,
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

    private Usuario construirUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNombre(txtNombre.getText());
        usuario.setApellidoPaterno(txtApellidoPaterno.getText());
        usuario.setApellidoMaterno(txtApellidoMaterno.getText());
        usuario.setCorreo(txtCorreo.getText());
        return usuario;
    }

    private Estudiante construirEstudiante() {
        Estudiante estudiante = new Estudiante();
        estudiante.setMatricula(txtMatricula.getText());
        estudiante.setInstitucionProcedencia(txtUniversidad.getText());

        TipoEstudianteEnum tipoSeleccionado = cmbTipoEstudiante.getValue();
        if (tipoSeleccionado != null) {
            estudiante.setIdTipoEstudiante(
                    tipoSeleccionado.getIdTipoEstudiante());
        }

        LocalDate fechaInicio = dtpFechaInicio.getValue();
        if (fechaInicio != null) {
            estudiante.setFechaIngreso(Date.valueOf(fechaInicio));
        }

        LocalDate fechaFin = dtpFechaFin.getValue();
        if (fechaFin != null) {
            estudiante.setFechaEgreso(Date.valueOf(fechaFin));
        }

        return estudiante;
    }

    private String generarContrasenaTemporal() {
        SecureRandom generadorAleatorio = new SecureRandom();
        StringBuilder contrasena =
                new StringBuilder(LONGITUD_CONTRASENA_TEMPORAL);

        for (int i = 0; i < LONGITUD_CONTRASENA_TEMPORAL; i++) {
            int indice = generadorAleatorio.nextInt(
                    CARACTERES_CONTRASENA.length());
            contrasena.append(CARACTERES_CONTRASENA.charAt(indice));
        }
        return contrasena.toString();
    }

    private String construirNombreCompleto(Usuario usuario) {
        StringBuilder nombre = new StringBuilder();
        nombre.append(usuario.getNombre())
                .append(" ")
                .append(usuario.getApellidoPaterno());

        if (Utilidades.esTextoValido(usuario.getApellidoMaterno())) {
            nombre.append(" ").append(usuario.getApellidoMaterno());
        }
        return nombre.toString();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
