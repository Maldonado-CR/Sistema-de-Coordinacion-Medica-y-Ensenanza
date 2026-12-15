/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio;

import java.util.ArrayList;
import java.util.List;
import scme.dominio.contrato.IHorarioRepositorio;
import scme.dominio.pojo.Guardia;
import scme.dominio.pojo.Horario;
import scme.modelo.excepciones.BaseDatosException;
import scme.utilidades.Utilidades;

/**
 *
 * @author cinth
 */
public class HorarioDM {
    private static final int ID_INVALIDO = 0;
    private static final int SIN_HORAS = 0;
    private static final String FILTRO_TODOS = "Todos";

    private final IHorarioRepositorio contrato;

    public HorarioDM(IHorarioRepositorio contrato) {
        this.contrato = contrato;
    }

    public List<Horario> obtenerHorariosRegulares(int idEstudiante) throws BaseDatosException {
        List<Horario> horarios = new ArrayList<Horario>();
        if (idEstudiante > ID_INVALIDO) {
            horarios = contrato.obtenerHorariosPorEstudiante(idEstudiante);
        }
        return horarios;
    }

    public List<Guardia> obtenerGuardiasProgramadas(int idEstudiante, String filtroEstado)
            throws BaseDatosException {
        List<Guardia> guardias = new ArrayList<Guardia>();
        if (idEstudiante > ID_INVALIDO) {
            String filtroNormalizado = Utilidades.esTextoValido(filtroEstado)
                    ? filtroEstado.trim()
                    : FILTRO_TODOS;
            guardias = contrato.obtenerGuardiasPorEstudiante(idEstudiante, filtroNormalizado);
        }
        return guardias;
    }
    
    public int obtenerIdEstudiantePorUsuario(int idUsuario) throws BaseDatosException {
        int idEstudiante = ID_INVALIDO;
        if (idUsuario > ID_INVALIDO) {
            idEstudiante = contrato.obtenerIdEstudiantePorUsuario(idUsuario);
        }
        return idEstudiante;
    }

    public int calcularTotalHorasGuardias(List<Guardia> guardias) {
        int totalHoras = SIN_HORAS;
        if (guardias != null) {
            for (Guardia guardiaActual : guardias) {
                totalHoras += guardiaActual.getHorasProgramadas();
            }
        }
        return totalHoras;
    }
}
