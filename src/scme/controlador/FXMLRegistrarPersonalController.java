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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.PersonalDM;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.dao.PersonalDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLRegistrarPersonalController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLRegistrarPersonalController.class.getName());

    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int CUPO_TUTOR_POR_DEFECTO = 20;
    private static final int SIN_CUPO_TUTOR = 0;
    private static final int LIMITE_DIVISION_APELLIDOS = 2;
    private static final int INDICE_APELLIDO_PATERNO = 0;
    private static final int INDICE_APELLIDO_MATERNO = 1;
    private static final String EXPRESION_ESPACIOS = "\\s+";

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtCorreo;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private ComboBox<Rol> cmbRol;

    private PersonalDM personalDM;
    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        personalDM = new PersonalDM(new PersonalDAO());
        cargarCatalogoRoles();
    }

    /**
     * Recibe los datos del administrador autenticado que ejecuta el registro.
     *
     * @param usuarioSesion Usuario en sesión.
     */
    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleBotonRegistrar(ActionEvent evento) {
        Rol rolSeleccionado = cmbRol.getValue();

        if (rolSeleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_PERSONAL,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_PERSONAL,
                    Alert.AlertType.WARNING);
        } else {
            Personal nuevoPersonal = construirObjetoPersonal(rolSeleccionado);

            try {
                OperacionResultado resultado = personalDM.registrarPersonal(
                        nuevoPersonal, obtenerIdUsuarioEjecutor());

                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_PERSONAL,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_REGISTRO_PERSONAL,
                            resultado.getMensaje(),
                            Alert.AlertType.INFORMATION);
                    limpiarFormulario();
                    cerrarVentana(evento);
                }
            } catch (BaseDatosException excepcion) {
                BITACORA.log(Level.SEVERE,
                        "Error de base de datos al registrar personal.", excepcion);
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

    private void cargarCatalogoRoles() {
        try {
            List<Rol> rolesDisponibles = personalDM.obtenerRolesPersonal();
            cmbRol.setItems(FXCollections.observableArrayList(rolesDisponibles));
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al cargar el catálogo de roles de personal.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private Personal construirObjetoPersonal(Rol rolSeleccionado) {
        Personal personal = new Personal();
        personal.setNombre(txtNombre.getText());
        asignarApellidos(personal, txtApellidos.getText());
        personal.setCorreo(txtCorreo.getText());
        personal.setPassword(txtPassword.getText());
        personal.setIdRol(rolSeleccionado.getIdRol());
        personal.setPuesto(rolSeleccionado.getNombre());

        int cupoTutorados = (rolSeleccionado == Rol.TUTOR)
                ? CUPO_TUTOR_POR_DEFECTO
                : SIN_CUPO_TUTOR;
        personal.setCupoTutorados(cupoTutorados);
        return personal;
    }

    private void asignarApellidos(Personal personal, String apellidosCompletos) {
        if (Utilidades.esTextoValido(apellidosCompletos)) {
            String[] partesApellidos = apellidosCompletos.trim().split(
                    EXPRESION_ESPACIOS, LIMITE_DIVISION_APELLIDOS);
            personal.setApellidoPaterno(partesApellidos[INDICE_APELLIDO_PATERNO]);
            if (partesApellidos.length > INDICE_APELLIDO_MATERNO) {
                personal.setApellidoMaterno(partesApellidos[INDICE_APELLIDO_MATERNO]);
            } else {
                personal.setApellidoMaterno(null);
            }
        }
    }

    private void limpiarFormulario() {
        txtNombre.clear();
        txtApellidos.clear();
        txtCorreo.clear();
        txtPassword.clear();
        cmbRol.setValue(null);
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
