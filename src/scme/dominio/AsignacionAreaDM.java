/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import scme.dominio.contrato.IAsignacionAreaRepositorio;
import scme.dominio.pojo.Area;
import scme.dominio.pojo.AsignacionArea;
import scme.dominio.pojo.Estudiante;
import scme.dominio.pojo.OperacionResultado;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.ConstantesMensajesSistema;

/**
 *
 * @author cinth
 */
public class AsignacionAreaDM {
    
    private static final int ID_INVALIDO = 0;
    private static final int CUPO_AGOTADO = 0;

    private final IAsignacionAreaRepositorio contrato;

    public AsignacionAreaDM(IAsignacionAreaRepositorio contrato) {
        this.contrato = contrato;
    }

    public List<Estudiante> obtenerEstudiantesActivos() throws BaseDatosException {
        return contrato.obtenerEstudiantesActivos();
    }

    public List<Area> obtenerAreasActivas() throws BaseDatosException {
        return contrato.obtenerAreasActivas();
    }

    public int obtenerCupoDisponibleArea(Area area) throws BaseDatosException {
        int cupoDisponible = CUPO_AGOTADO;
        if (area != null && area.getIdArea() > ID_INVALIDO) {
            int estudiantesAsignados = contrato.contarEstudiantesEnArea(area.getIdArea());
            int diferencia = area.getCapacidadMaxima() - estudiantesAsignados;
            cupoDisponible = (diferencia > CUPO_AGOTADO) ? diferencia : CUPO_AGOTADO;
        }
        return cupoDisponible;
    }
    
    public OperacionResultado asignarAreaEstudiante(AsignacionArea asignacion,
            Area areaSeleccionada, int idUsuarioEjecutor) throws BaseDatosException {
        OperacionResultado resultado;

        if (!sonDatosObligatoriosValidos(asignacion, areaSeleccionada, idUsuarioEjecutor)) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.CAMPOS_OBLIGATORIOS_ASIGNACION);
        } else if (!esFechaValida(asignacion.getFechaInicio())) {
            resultado = new OperacionResultado(true,
                    ConstantesMensajesSistema.FECHA_INICIO_ASIGNACION_INVALIDA);
        } else {
            String periodoNormalizado = asignacion.getPeriodo().trim();
            boolean yaAsignadoEnPeriodo = contrato.tieneAsignacionEnPeriodo(
                    asignacion.getIdEstudiante(), periodoNormalizado);

            if (yaAsignadoEnPeriodo) {
                resultado = new OperacionResultado(true,
                        ConstantesMensajesSistema.ESTUDIANTE_YA_ASIGNADO_PERIODO);
            } else {
                int estudiantesEnArea = contrato.contarEstudiantesEnArea(
                        areaSeleccionada.getIdArea());

                if (estudiantesEnArea >= areaSeleccionada.getCapacidadMaxima()) {
                    resultado = new OperacionResultado(true,
                            ConstantesMensajesSistema.AREA_SIN_CUPO);
                } else {
                    asignacion.setIdArea(areaSeleccionada.getIdArea());
                    asignacion.setPeriodo(periodoNormalizado);
                    asignacion.setFechaInicio(asignacion.getFechaInicio().trim());

                    boolean asignacionGuardada = contrato.asignarAreaEstudiante(
                            asignacion, idUsuarioEjecutor);

                    if (asignacionGuardada) {
                        resultado = new OperacionResultado(false,
                                ConstantesMensajesSistema.ASIGNACION_AREA_REGISTRADA);
                    } else {
                        resultado = new OperacionResultado(true,
                                ConstantesMensajesSistema.ERROR_ASIGNACION_AREA);
                    }
                }
            }
        }

        return resultado;
    }

    private boolean sonDatosObligatoriosValidos(AsignacionArea asignacion,
            Area areaSeleccionada, int idUsuarioEjecutor) {
        return asignacion != null
                && asignacion.getIdEstudiante() > ID_INVALIDO
                && areaSeleccionada != null
                && areaSeleccionada.getIdArea() > ID_INVALIDO
                && asignacion.getPeriodo() != null
                && !asignacion.getPeriodo().trim().isEmpty()
                && asignacion.getFechaInicio() != null
                && !asignacion.getFechaInicio().trim().isEmpty()
                && idUsuarioEjecutor > ID_INVALIDO;
    }

    private boolean esFechaValida(String fechaTexto) {
        boolean fechaValida = false;
        try {
            LocalDate.parse(fechaTexto.trim());
            fechaValida = true;
        } catch (DateTimeParseException excepcion) {
            fechaValida = false;
        }
        return fechaValida;
    }
}
