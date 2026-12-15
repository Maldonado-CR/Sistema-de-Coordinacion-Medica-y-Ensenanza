/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.EstudianteDM;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.enumeraciones.EstatusUsuarioEnum;
import scme.dominio.pojo.enumeraciones.TipoEstudianteEnum;
import scme.modelo.dao.EstudianteDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 * FXML Controller class
 *
 * @author Maria Jose
 */
public class FXMLModificarEstudianteController implements Initializable {
    
    private static final Logger LOGGER = Logger.getLogger(FXMLModificarEstudianteController.class.getName());
    private static final int MAX_SUGERENCIAS = 8;
    private static final double DESPLAZAMIENTO_MENU = 0.0;
    private static final String SEPARADOR_SUGERENCIA = " - ";
    private static final String ESPACIO = " ";
    private static final String CADENA_VACIA = "";

    @FXML
    private TextField txtBuscarMatricula;
    @FXML
    private Button btnBuscar;
    @FXML
    private TextField txtMatricula;
    @FXML
    private ComboBox<TipoEstudianteEnum> cmbEspecialidad;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidoPaterno;
    @FXML
    private TextField txtApellidoMaterno;
    @FXML
    private TextField txtCorreo;
    @FXML
    private ComboBox<EstatusUsuarioEnum> cmbEstatus;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardarCambios;
    
    private EstudianteDM estudianteDM;
    private Estudiante estudianteActual;
    private List<Estudiante> estudiantesActivos;
    private ContextMenu menuSugerencias;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        estudianteDM = new EstudianteDM(new EstudianteDAO());
        estudiantesActivos = new ArrayList<>();
        menuSugerencias = new ContextMenu();
        cargarCatalogos();
        cargarEstudiantesActivos();
        configurarAutoCompletadoMatricula();
        habilitarFormulario(false);
    }

    private void cargarCatalogos() {
        cmbEstatus.setItems(
                FXCollections.observableArrayList(EstatusUsuarioEnum.values()));
        cmbEspecialidad.setItems(
                FXCollections.observableArrayList(TipoEstudianteEnum.values()));
    }

    @FXML
    private void manejarBotonBuscar(ActionEvent evento) {
        String matricula = txtBuscarMatricula.getText();
        if (!Utilidades.esTextoValido(matricula)) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_BUSQUEDA_ESTUDIANTE,
                    ConstantesMensajesSistema.CRITERIO_BUSQUEDA_ESTUDIANTE_VACIO,
                    Alert.AlertType.WARNING);
        } else {
            try {
                estudianteActual = estudianteDM.obtenerEstudiantePorMatricula(
                        matricula);
                if (estudianteActual == null) {
                    habilitarFormulario(false);
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_BUSQUEDA_ESTUDIANTE,
                            ConstantesMensajesSistema.ESTUDIANTE_NO_ENCONTRADO,
                            Alert.AlertType.INFORMATION);
                } else {
                    cargarDatosEstudianteEnVista(estudianteActual);
                    habilitarFormulario(true);
                }
            } catch (BaseDatosException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_BUSCAR_ESTUDIANTE,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void manejarBotonGuardarCambios(ActionEvent evento) {
        if (estudianteActual == null) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                    ConstantesMensajesSistema.BUSCAR_ESTUDIANTE_PRIMERO,
                    Alert.AlertType.WARNING);
        } else {
            actualizarDatosEnObjeto();
            try {
                OperacionResultado resultado = estudianteDM.modificarEstudiante(
                        estudianteActual);
                if (resultado.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_VALIDACION_DATOS,
                            resultado.getMensaje(),
                            Alert.AlertType.WARNING);
                } else {
                    Utilidades.mostrarAlertaSimple(
                            ConstantesMensajesSistema.TITULO_ACTUALIZACION_ESTUDIANTE,
                            resultado.getMensaje(),
                            Alert.AlertType.INFORMATION);
                    cerrarVentana();
                }
            } catch (BaseDatosException excepcion) {
                LOGGER.log(Level.SEVERE,
                        ConstantesMensajesSistema.ERROR_ACTUALIZAR_ESTUDIANTE,
                        excepcion);
                Utilidades.mostrarAlertaSimple(
                        ConstantesMensajesSistema.TITULO_ERROR_SERVIDOR,
                        excepcion.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void manejarBotonCancelar(ActionEvent evento) {
        cerrarVentana();
    }

    private void cargarDatosEstudianteEnVista(Estudiante estudiante) {
        txtMatricula.setText(estudiante.getMatricula());
        txtNombre.setText(estudiante.getNombre());
        txtApellidoPaterno.setText(estudiante.getApellidoPaterno());

        String apellidoMaterno = (estudiante.getApellidoMaterno() != null)
                ? estudiante.getApellidoMaterno()
                : "";
        txtApellidoMaterno.setText(apellidoMaterno);
        txtCorreo.setText(estudiante.getCorreo());

        cmbEspecialidad.setValue(TipoEstudianteEnum.obtenerPorId(
                estudiante.getIdTipoEstudiante()));
        cmbEstatus.setValue(EstatusUsuarioEnum.obtenerPorId(
                estudiante.getIdEstatus()));
    }

    private void actualizarDatosEnObjeto() {
        estudianteActual.setNombre(txtNombre.getText());
        estudianteActual.setApellidoPaterno(txtApellidoPaterno.getText());
        estudianteActual.setApellidoMaterno(txtApellidoMaterno.getText());
        estudianteActual.setCorreo(txtCorreo.getText());

        TipoEstudianteEnum tipoSeleccionado = cmbEspecialidad.getValue();
        if (tipoSeleccionado != null) {
            estudianteActual.setIdTipoEstudiante(
                    tipoSeleccionado.getIdTipoEstudiante());
        }

        EstatusUsuarioEnum estatusSeleccionado = cmbEstatus.getValue();
        if (estatusSeleccionado != null) {
            estudianteActual.setIdEstatus(estatusSeleccionado.getIdEstatus());
        }
    }

    private void habilitarFormulario(boolean estaHabilitado) {
        cmbEspecialidad.setDisable(!estaHabilitado);
        txtNombre.setDisable(!estaHabilitado);
        txtApellidoPaterno.setDisable(!estaHabilitado);
        txtApellidoMaterno.setDisable(!estaHabilitado);
        txtCorreo.setDisable(!estaHabilitado);
        cmbEstatus.setDisable(!estaHabilitado);
        btnGuardarCambios.setDisable(!estaHabilitado);
    }
    
    private void cargarEstudiantesActivos() {
        try {
            estudiantesActivos = estudianteDM.obtenerEstudiantesActivos();
        } catch (BaseDatosException ex) {
            LOGGER.log(Level.SEVERE, ConstantesMensajesSistema.ERROR_CARGAR_CATALOGOS, ex);
        }
    }
    
    private void configurarAutoCompletadoMatricula() {
        txtBuscarMatricula.textProperty().addListener(
                (obs, anterior, nuevo) -> mostrarSugerencias(nuevo));

        txtBuscarMatricula.focusedProperty().addListener(
                (obs, teniaFoco, tieneFoco) -> {
                    if (!tieneFoco) {
                        menuSugerencias.hide();
                    }
                });
    }

    private void mostrarSugerencias(String textoIngresado) {
        String filtro = (textoIngresado != null)
                ? textoIngresado.trim().toLowerCase()
                : CADENA_VACIA;

        if (filtro.isEmpty() || !txtBuscarMatricula.isFocused()) {
            menuSugerencias.hide();
            return;
        }

        List<MenuItem> elementos = new ArrayList<>();
        for (Estudiante estudiante : estudiantesActivos) {
            String matricula = estudiante.getMatricula();
            if (matricula != null
                    && matricula.toLowerCase().startsWith(filtro)) {
                elementos.add(crearElementoSugerencia(estudiante));
                if (elementos.size() >= MAX_SUGERENCIAS) {
                    break;
                }
            }
        }

        if (elementos.isEmpty()) {
            menuSugerencias.hide();
        } else {
            menuSugerencias.getItems().setAll(elementos);
            if (!menuSugerencias.isShowing()) {
                menuSugerencias.show(txtBuscarMatricula, Side.BOTTOM,
                        DESPLAZAMIENTO_MENU, DESPLAZAMIENTO_MENU);
            }
        }
    }

    private MenuItem crearElementoSugerencia(Estudiante estudiante) {
        String etiqueta = estudiante.getMatricula()
                + SEPARADOR_SUGERENCIA
                + estudiante.getNombre()
                + ESPACIO
                + estudiante.getApellidoPaterno();
        MenuItem opcion = new MenuItem(etiqueta);
        opcion.setOnAction(evento -> seleccionarEstudianteSugerido(estudiante));
        return opcion;
    }

    private void seleccionarEstudianteSugerido(Estudiante estudiante) {
        menuSugerencias.hide();
        txtBuscarMatricula.setText(estudiante.getMatricula());
        estudianteActual = estudiante;
        cargarDatosEstudianteEnVista(estudianteActual);
        habilitarFormulario(true);
    }
    
    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
