/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.dao.GuardiaDAO;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;
import scme.utilidades.Utilidades;

/**
 *
 * @author cinth
 */
public class GuardiaDM {
    
    private static final int ID_INVALIDO = 0;
    private static final int HORAS_MINIMAS_VALIDAS = 1;
    private static final int SIN_GUARDIA_EXCLUIR = 0;

    private static final String PATRON_FECHA_HORA_SQL = "yyyy-MM-dd HH:mm:ss";
    private static final String ESTATUS_COMPLETADA = "Completada";
    private static final String ESTATUS_INASISTENCIA = "Inasistencia";
    private static final String ESTATUS_CANCELADA = "Cancelada";

    private static final DateTimeFormatter FORMATEADOR_SQL =
            DateTimeFormatter.ofPattern(PATRON_FECHA_HORA_SQL);

    private final GuardiaDAO guardiaDAO;

    public GuardiaDM() {
        this(new GuardiaDAO());
    }

    public GuardiaDM(GuardiaDAO guardiaDAO) {
        this.guardiaDAO = guardiaDAO;
    }

    public List<Estudiante> obtenerEstudiantesConAreaVigente() throws BaseDatosException {
        return guardiaDAO.obtenerEstudiantesConAreaVigente();
    }

    public List<Guardia> obtenerGuardiasRegistradas() throws BaseDatosException {
        return guardiaDAO.obtenerGuardiasRegistradas();
    }

    public OperacionResultado registrarGuardia(Guardia guardia, int idUsuarioEjecutor)
            throws BaseDatosException {
        OperacionResultado resultadoValidacion = validarDatosBaseGuardia(guardia);
        if (resultadoValidacion.isError()) {
            return resultadoValidacion;
        }

        int idAreaVigente = guardiaDAO.obtenerIdAreaVigenteEstudiante(guardia.getIdEstudiante());
        if (idAreaVigente <= ID_INVALIDO) {
            return crearResultado(true, ConstantesMensajesSistema.ESTUDIANTE_SIN_AREA_VIGENTE);
        }
        guardia.setIdArea(idAreaVigente);

        boolean existeEmpalme = guardiaDAO.existeEmpalmeGuardia(
                guardia.getIdEstudiante(),
                guardia.getFechaInicio(),
                guardia.getFechaFin(),
                SIN_GUARDIA_EXCLUIR);
        if (existeEmpalme) {
            return crearResultado(true, ConstantesMensajesSistema.GUARDIA_EMPALMADA);
        }

        boolean registroExitoso = guardiaDAO.registrarGuardia(guardia, idUsuarioEjecutor);
        if (!registroExitoso) {
            return crearResultado(true, ConstantesMensajesSistema.ERROR_REGISTRAR_GUARDIA);
        }

        return crearResultado(false, ConstantesMensajesSistema.GUARDIA_REGISTRADA_EXITO);
    }

    public OperacionResultado modificarGuardia(Guardia guardia, int idUsuarioEjecutor)
            throws BaseDatosException {
        if (guardia == null || guardia.getIdGuardia() <= ID_INVALIDO) {
            return crearResultado(true, ConstantesMensajesSistema.SELECCIONAR_GUARDIA_MODIFICAR);
        }

        OperacionResultado resultadoValidacion = validarDatosBaseGuardia(guardia);
        if (resultadoValidacion.isError()) {
            return resultadoValidacion;
        }

        if (!Utilidades.esTextoValido(guardia.getEstatus())) {
            return crearResultado(true, ConstantesMensajesSistema.ESTATUS_GUARDIA_OBLIGATORIO);
        }

        String estatusLimpio = guardia.getEstatus().trim();
        if (esEstatusDeCierre(estatusLimpio) && !haConcluidoGuardia(guardia.getFechaFin())) {
            return crearResultado(true,
                    ConstantesMensajesSistema.GUARDIA_NO_CONCLUIDA_PARA_ESTATUS);
        }

        if (!ESTATUS_CANCELADA.equalsIgnoreCase(estatusLimpio)) {
            boolean existeEmpalme = guardiaDAO.existeEmpalmeGuardia(
                    guardia.getIdEstudiante(),
                    guardia.getFechaInicio(),
                    guardia.getFechaFin(),
                    guardia.getIdGuardia());
            if (existeEmpalme) {
                return crearResultado(true, ConstantesMensajesSistema.GUARDIA_EMPALMADA);
            }
        }

        boolean modificacionExitosa = guardiaDAO.modificarGuardia(guardia, idUsuarioEjecutor);
        if (!modificacionExitosa) {
            return crearResultado(true, ConstantesMensajesSistema.ERROR_MODIFICAR_GUARDIA);
        }

        return crearResultado(false, ConstantesMensajesSistema.GUARDIA_MODIFICADA_EXITO);
    }

    private boolean esEstatusDeCierre(String estatus) {
        return ESTATUS_COMPLETADA.equalsIgnoreCase(estatus)
                || ESTATUS_INASISTENCIA.equalsIgnoreCase(estatus);
    }

    private boolean haConcluidoGuardia(String fechaFinSql) {
        boolean concluida = false;
        try {
            LocalDateTime fechaHoraFin = LocalDateTime.parse(fechaFinSql.trim(), FORMATEADOR_SQL);
            concluida = !fechaHoraFin.isAfter(LocalDateTime.now());
        } catch (DateTimeParseException excepcion) {
            concluida = false;
        }
        return concluida;
    }

    private OperacionResultado validarDatosBaseGuardia(Guardia guardia) {
        if (guardia == null
                || guardia.getIdEstudiante() <= ID_INVALIDO
                || !Utilidades.esTextoValido(guardia.getFechaInicio())
                || !Utilidades.esTextoValido(guardia.getFechaFin())) {
            return crearResultado(true, ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_GUARDIA);
        }

        if (guardia.getHorasProgramadas() < HORAS_MINIMAS_VALIDAS) {
            return crearResultado(true, ConstantesMensajesSistema.HORAS_GUARDIA_INVALIDAS);
        }

        return crearResultado(false, null);
    }

    private OperacionResultado crearResultado(boolean error, String mensaje) {
        OperacionResultado resultado = new OperacionResultado();
        resultado.setError(error);
        resultado.setMensaje(mensaje);
        return resultado;
    }
}
