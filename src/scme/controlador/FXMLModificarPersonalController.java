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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.PersonalDM;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Personal;
import scme.dominio.pojo.Usuario;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.Rol;
import scme.modelo.dao.PersonalDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.modelo.servicio.ServicioCorreo;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author cinth
 */
public class FXMLModificarPersonalController implements Initializable {

    private static final Logger BITACORA = Logger.getLogger(
            FXMLModificarPersonalController.class.getName());

    private static final int ID_USUARIO_POR_DEFECTO = 1;
    private static final int SIN_CUPO_TUTOR = 0;
    private static final int CUPO_TUTOR_POR_DEFECTO = 20;
    private static final int LIMITE_DIVISION_APELLIDOS = 2;
    private static final int INDICE_APELLIDO_PATERNO = 0;
    private static final int INDICE_APELLIDO_MATERNO = 1;
    private static final String CADENA_VACIA = "";
    private static final String ESPACIO = " ";
    private static final String EXPRESION_ESPACIOS = "\\s+";

    @FXML
    private TextField txtFiltroPersonal;
    @FXML
    private ComboBox<Personal> cmbPersonalExistente;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtCorreo;
    @FXML
    private ComboBox<Rol> cmbRol;
    @FXML
    private ComboBox<EstatusUsuarioEnum> cmbEstado;

    private PersonalDM personalDM;
    private Usuario usuarioSesion;
    private List<Personal> listaCompletaPersonal;
    private ObservableList<Personal> personalFiltrado;
    private Personal personalSeleccionado;
    private String correoOriginalSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        personalDM = new PersonalDM(new PersonalDAO());
        listaCompletaPersonal = new ArrayList<Personal>();
        personalFiltrado = FXCollections.observableArrayList();
        cmbPersonalExistente.setItems(personalFiltrado);

        configurarFiltroEnTiempoReal();
        cargarCatalogos();
        cargarListaPersonalRegistrado();
        habilitarFormularioEdicion(false);
    }

    public void inicializarUsuario(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
    }

    @FXML
    private void handleSeleccionPersonal(ActionEvent evento) {
        Personal seleccionado = cmbPersonalExistente.getValue();
        if (seleccionado == null) {
            limpiarFormularioEdicion();
            habilitarFormularioEdicion(false);
        } else {
            personalSeleccionado = seleccionado;
            correoOriginalSeleccionado = seleccionado.getCorreo();
            cargarDatosEnFormulario(seleccionado);
            habilitarFormularioEdicion(true);
        }
    }

    @FXML
    private void handleBotonGuardarCambios(ActionEvent evento) {
        if (personalSeleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_PERSONAL,
                    ConstantesMensajesSistema.SELECCIONAR_PERSONAL_MODIFICAR,
                    Alert.AlertType.WARNING);
        } else {
            Rol rolSeleccionado = cmbRol.getValue();
            EstatusUsuarioEnum estatusSeleccionado = cmbEstado.getValue();

            if (rolSeleccionado == null || estatusSeleccionado == null) {
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_VALIDACION_PERSONAL,
                        ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_PERSONAL,
                        Alert.AlertType.WARNING);
            } else {
                String correoAnterior = correoOriginalSeleccionado;
                aplicarCambiosAlObjeto(rolSeleccionado, estatusSeleccionado);

                try {
                    OperacionResultado resultado = personalDM.modificarPersonal(
                            personalSeleccionado, obtenerIdUsuarioEjecutor());

                    if (resultado.isError()) {
                        Utilidades.mostrarAlertaSimple(
                                ConstantesMensajesSistema.TITULO_VALIDACION_PERSONAL,
                                resultado.getMensaje(),
                                Alert.AlertType.WARNING);
                    } else {
                        boolean correoFueModificado = esCorreoModificado(
                                correoAnterior, personalSeleccionado.getCorreo());
                        if (correoFueModificado) {
                            notificarCambioCorreoEnSegundoPlano(
                                    personalSeleccionado.getCorreo(),
                                    personalSeleccionado.obtenerNombreCompleto(),
                                    rolSeleccionado.getNombre());
                        }

                        String mensajeConfirmacion = correoFueModificado
                                ? ConstantesMensajesSistema.PERSONAL_ACTUALIZADO_CORREO_ENVIADO
                                : resultado.getMensaje();

                        Utilidades.mostrarAlertaSimple(
                                ConstantesMensajesSistema.TITULO_MODIFICACION_PERSONAL,
                                mensajeConfirmacion,
                                Alert.AlertType.INFORMATION);
                        limpiarTodoElFormulario();
                        cerrarVentana(evento);
                    }
                } catch (BaseDatosException excepcion) {
                    BITACORA.log(Level.SEVERE,
                            "Error de base de datos al modificar personal.", excepcion);
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                            excepcion.getMessage(),
                            Alert.AlertType.ERROR);
                }
            }
        }
    }

    @FXML
    private void handleBotonCancelar(ActionEvent evento) {
        limpiarTodoElFormulario();
        cerrarVentana(evento);
    }

    private void configurarFiltroEnTiempoReal() {
        txtFiltroPersonal.textProperty().addListener(
                (observable, textoAnterior, textoNuevo) -> filtrarListaPersonal(textoNuevo));
    }

    private void filtrarListaPersonal(String textoFiltro) {
        limpiarFormularioEdicion();
        habilitarFormularioEdicion(false);

        if (!Utilidades.esTextoValido(textoFiltro)) {
            personalFiltrado.setAll(listaCompletaPersonal);
        } else {
            String criterio = textoFiltro.trim().toLowerCase(Locale.ROOT);
            List<Personal> coincidencias = new ArrayList<Personal>();
            for (Personal miembro : listaCompletaPersonal) {
                if (miembro.toString().toLowerCase(Locale.ROOT).contains(criterio)) {
                    coincidencias.add(miembro);
                }
            }
            personalFiltrado.setAll(coincidencias);
        }
    }

    private void cargarCatalogos() {
        try {
            List<Rol> rolesDisponibles = personalDM.obtenerRolesPersonal();
            List<EstatusUsuarioEnum> estatusDisponibles = personalDM.obtenerEstatusUsuario();
            cmbRol.setItems(FXCollections.observableArrayList(rolesDisponibles));
            cmbEstado.setItems(FXCollections.observableArrayList(estatusDisponibles));
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al cargar catálogos de modificación de personal.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarListaPersonalRegistrado() {
        try {
            listaCompletaPersonal = personalDM.obtenerTodoElPersonal();
            personalFiltrado.setAll(listaCompletaPersonal);
        } catch (BaseDatosException excepcion) {
            BITACORA.log(Level.SEVERE,
                    "Error al cargar la lista de personal registrado.", excepcion);
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                    excepcion.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarDatosEnFormulario(Personal personal) {
        txtNombre.setText(personal.getNombre());
        String apellidos = personal.getApellidoPaterno();
        if (Utilidades.esTextoValido(personal.getApellidoMaterno())) {
            apellidos = apellidos + ESPACIO + personal.getApellidoMaterno().trim();
        }
        txtApellidos.setText(apellidos);
        txtCorreo.setText(personal.getCorreo());
        cmbRol.setValue(Rol.obtenerPorId(personal.getIdRol()));
        cmbEstado.setValue(EstatusUsuarioEnum.obtenerPorId(personal.getIdEstatus()));
    }

    private void aplicarCambiosAlObjeto(Rol rolSeleccionado,
            EstatusUsuarioEnum estatusSeleccionado) {
        personalSeleccionado.setNombre(txtNombre.getText());
        asignarApellidos(personalSeleccionado, txtApellidos.getText());
        personalSeleccionado.setCorreo(txtCorreo.getText());
        personalSeleccionado.setIdRol(rolSeleccionado.getIdRol());
        personalSeleccionado.setRol(rolSeleccionado.getNombre());
        personalSeleccionado.setIdEstatus(estatusSeleccionado.getIdEstatus());

        if (!Utilidades.esTextoValido(personalSeleccionado.getPuesto())) {
            personalSeleccionado.setPuesto(rolSeleccionado.getNombre());
        }
        if (rolSeleccionado == Rol.TUTOR
                && personalSeleccionado.getCupoTutorados() <= SIN_CUPO_TUTOR) {
            personalSeleccionado.setCupoTutorados(CUPO_TUTOR_POR_DEFECTO);
        }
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

    private boolean esCorreoModificado(String correoAnterior, String correoNuevo) {
        if (!Utilidades.esTextoValido(correoAnterior)
                || !Utilidades.esTextoValido(correoNuevo)) {
            return false;
        }
        return !correoAnterior.trim().equalsIgnoreCase(correoNuevo.trim());
    }

    private void notificarCambioCorreoEnSegundoPlano(
            final String correoNuevo, final String nombreCompleto, final String rolUsuario) {
        Task<Void> tareaEnvioCorreo = new Task<Void>() {
            @Override
            protected Void call() {
                ServicioCorreo.enviarCorreoActualizacionCorreo(
                        correoNuevo, nombreCompleto, rolUsuario);
                return null;
            }
        };
        Thread hiloEnvio = new Thread(tareaEnvioCorreo);
        hiloEnvio.setDaemon(true);
        hiloEnvio.start();
    }

    private void habilitarFormularioEdicion(boolean habilitado) {
        txtNombre.setDisable(!habilitado);
        txtApellidos.setDisable(!habilitado);
        txtCorreo.setDisable(!habilitado);
        cmbRol.setDisable(!habilitado);
        cmbEstado.setDisable(!habilitado);
    }

    private void limpiarFormularioEdicion() {
        personalSeleccionado = null;
        correoOriginalSeleccionado = null;
        txtNombre.clear();
        txtApellidos.clear();
        txtCorreo.clear();
        cmbRol.setValue(null);
        cmbEstado.setValue(null);
    }

    private void limpiarTodoElFormulario() {
        limpiarFormularioEdicion();
        txtFiltroPersonal.setText(CADENA_VACIA);
        cmbPersonalExistente.setValue(null);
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
