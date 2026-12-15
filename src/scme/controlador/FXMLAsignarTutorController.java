/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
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
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;
import scme.dominio.AsignacionTutorDM;
import scme.dominio.EstudianteDM;
import scme.dominio.PersonalDM;
import scme.dominio.pojo.AsignacionTutor;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusAsignacion;
import scme.modelo.dao.AsignacionTutorDAO;
import scme.modelo.dao.EstudianteDAO;
import scme.modelo.dao.PersonalDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.modelo.servicio.ServicioCorreo;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLAsignarTutorController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(FXMLAsignarTutorController.class.getName());
    private static final String TIPO_ASIGNACION_TUTOR = "Tutor Clínico";
    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final String DETALLE_FECHA_INICIO_TUTORIA = "Fecha de inicio de tutoría: ";

    @FXML
    private ComboBox<Estudiante> cmbEstudiante;
    @FXML
    private ComboBox<Personal> cmbTutor;
    @FXML
    private DatePicker dpFechaAsignacion;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnConfirmarAsignacion;

    private AsignacionTutorDM asignacionTutorDM;
    private EstudianteDM estudianteDM;
    private PersonalDM personalDM;
    private ObservableList<Estudiante> estudiantesActivos;
    private ObservableList<Personal> tutoresDisponibles;
    private Usuario usuarioSesion;

    /**
     * Inicializa los catálogos de estudiantes y tutores disponibles.
     *
     * @param url ubicación utilizada para resolver rutas relativas.
     * @param rb recursos utilizados para localizar el objeto raíz.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        asignacionTutorDM = new AsignacionTutorDM(new AsignacionTutorDAO());
        estudianteDM = new EstudianteDM(new EstudianteDAO());
        personalDM = new PersonalDM(new PersonalDAO());
        estudiantesActivos = FXCollections.observableArrayList();
        tutoresDisponibles = FXCollections.observableArrayList();
        cmbEstudiante.setItems(estudiantesActivos);
        cmbTutor.setItems(tutoresDisponibles);
        cargarCatalogos();
    }
    
    public void inicializarUsuario(Usuario usuario) {
        this.usuarioSesion = usuario;
    }

    private void cargarCatalogos() {
        try {
            List<Estudiante> estudiantes =
                    estudianteDM.obtenerEstudiantesActivos();
            List<Personal> tutores = personalDM.obtenerTutoresDisponibles();
            
            estudiantesActivos.setAll(estudiantes);
            tutoresDisponibles.setAll(tutores);
            
            if (tutoresDisponibles.isEmpty()) {
                Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_ASIGNACION_TUTOR, 
                    ConstantesMensajesSistema.SIN_TUTORES_DISPONIBLES, Alert.AlertType.WARNING);
                cerrarVentana();
            }
        } catch (BaseDatosException ex) {
            LOGGER.log(Level.SEVERE,ConstantesMensajesSistema.ERROR_CARGAR_CATALOGOS,
                    ex);
            Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void manejarBotonConfirmarAsignacion(ActionEvent evento) {
        
        Estudiante estudiante = cmbEstudiante.getValue();
        Personal tutor = cmbTutor.getValue();
        LocalDate fechaInicio = dpFechaAsignacion.getValue();

        AsignacionTutor asignacion = construirAsignacion(estudiante, tutor, fechaInicio);
        
        int idUsuarioEjecutor = (usuarioSesion != null) ? usuarioSesion.getIdUsuario() 
                : ID_USUARIO_POR_DEFECTO;

        try {
            OperacionResultado resultado =
                    asignacionTutorDM.asignarTutor(asignacion, idUsuarioEjecutor);

            if (resultado.isError()) {
                Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                        resultado.getMensaje(), Alert.AlertType.WARNING);
            } else {
                notificarAsignacionPorCorreo(estudiante, tutor, fechaInicio);
                Utilidades.mostrarAlertaSimple(ConstantesMensajesSistema.TITULO_ASIGNACION_TUTOR,
                        resultado.getMensaje(),Alert.AlertType.INFORMATION);
                cerrarVentana();
            }
        } catch (BaseDatosException ex) {
            LOGGER.log(Level.SEVERE,
                    ConstantesMensajesSistema.ERROR_ASIGNAR_TUTOR, ex);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,ex.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void manejarBotonCancelar(ActionEvent evento) {
        cerrarVentana();
    }

    private AsignacionTutor construirAsignacion(Estudiante estudiante,Personal tutor, 
            LocalDate fechaInicio) {
        
        AsignacionTutor asignacion = new AsignacionTutor();
        
        if (estudiante != null) {
            asignacion.setIdEstudiante(estudiante.getIdEstudiante());
        }
        if (tutor != null) {
            asignacion.setIdPersonalTutor(tutor.getIdPersonal());
        }
        if (fechaInicio != null) {
            asignacion.setFechaInicio(Date.valueOf(fechaInicio));
        }
        asignacion.setEstatus(EstatusAsignacion.VIGENTE.getDescripcion());
        return asignacion;
    }

    private void notificarAsignacionPorCorreo(Estudiante estudiante,Personal tutor, 
            LocalDate fechaInicio) {
        
        if (estudiante != null && tutor != null
                && Utilidades.esTextoValido(estudiante.getCorreo())) {
            String nombreEstudiante = estudiante.getNombre() + " "
                    + estudiante.getApellidoPaterno();
            String nombreTutor = tutor.getNombre() + " "
                    + tutor.getApellidoPaterno();
            String detalles = DETALLE_FECHA_INICIO_TUTORIA + fechaInicio;
            ServicioCorreo.enviarCorreoAsignacion(estudiante.getCorreo(),nombreEstudiante,
                    TIPO_ASIGNACION_TUTOR,nombreTutor,detalles);
        }
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
