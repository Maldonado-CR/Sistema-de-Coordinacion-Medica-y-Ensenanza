/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package scme.controlador;

import java.net.URL;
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
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import scme.dominio.CursoDM;
import scme.dominio.pojo.Curso;
import scme.dominio.pojo.OperacionResultado;
import scme.dominio.pojo.Usuario;
import scme.modelo.dao.CursoDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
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
    private static final String ESTADO_ACTIVO = "Activo";
    private static final String ESTADO_INACTIVO = "Inactivo";

    @FXML
    private TextField txtNombreCurso;
    @FXML
    private TextField txtPeriodo;
    @FXML
    private TextField txtCupoMaximo;
    @FXML
    private TextField txtHorario;
    @FXML
    private ComboBox<String> cmbEstado;

    private CursoDM cursoDM;
    private Usuario usuarioSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cursoDM = new CursoDM(new CursoDAO());
        cargarCatalogoEstados();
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
    private void handleBotonRegistrarCurso(ActionEvent evento) {
        if (!validarCamposObligatorios()) {
            Utilidades.mostrarAlertaSimple(
                    ConstantesMensajesSistema.TITULO_VALIDACION_CURSO,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_CURSO,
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

    private void cargarCatalogoEstados() {
        cmbEstado.setItems(FXCollections.observableArrayList(
                ESTADO_ACTIVO, ESTADO_INACTIVO));
    }

    private boolean validarCamposObligatorios() {
        return Utilidades.esTextoValido(txtNombreCurso.getText())
                && Utilidades.esTextoValido(txtPeriodo.getText())
                && Utilidades.esTextoValido(txtCupoMaximo.getText())
                && Utilidades.esTextoValido(txtHorario.getText())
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
        nuevoCurso.setPeriodo(txtPeriodo.getText().trim());
        nuevoCurso.setHorario(txtHorario.getText().trim());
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
        txtPeriodo.clear();
        txtCupoMaximo.clear();
        txtHorario.clear();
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
