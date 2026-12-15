/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

import java.util.Locale;

/**
 *
 * @author cinth
 */
public class FilaHorarioSemanal {

    private static final String CELDA_VACIA = "—";
    private static final String SEPARADOR_ACTIVIDADES = " / ";

    private String franjaHoraria;
    private String lunes;
    private String martes;
    private String miercoles;
    private String jueves;
    private String viernes;
    private String sabado;
    private String domingo;

    public FilaHorarioSemanal(String franjaHoraria) {
        this.franjaHoraria = franjaHoraria;
        this.lunes = CELDA_VACIA;
        this.martes = CELDA_VACIA;
        this.miercoles = CELDA_VACIA;
        this.jueves = CELDA_VACIA;
        this.viernes = CELDA_VACIA;
        this.sabado = CELDA_VACIA;
        this.domingo = CELDA_VACIA;
    }

    public void asignarActividadPorDia(String diaSemana, String actividad) {
        if (diaSemana == null || actividad == null || actividad.trim().isEmpty()) {
            return;
        }
        String diaNormalizado = diaSemana.trim().toLowerCase(Locale.ROOT);
        if (diaNormalizado.startsWith("lun")) {
            lunes = combinarActividad(lunes, actividad);
        } else if (diaNormalizado.startsWith("mar")) {
            martes = combinarActividad(martes, actividad);
        } else if (diaNormalizado.startsWith("mi")) {
            miercoles = combinarActividad(miercoles, actividad);
        } else if (diaNormalizado.startsWith("jue")) {
            jueves = combinarActividad(jueves, actividad);
        } else if (diaNormalizado.startsWith("vie")) {
            viernes = combinarActividad(viernes, actividad);
        } else if (diaNormalizado.startsWith("sáb") || diaNormalizado.startsWith("sab")) {
            sabado = combinarActividad(sabado, actividad);
        } else if (diaNormalizado.startsWith("dom")) {
            domingo = combinarActividad(domingo, actividad);
        }
    }

    private String combinarActividad(String valorActual, String nuevaActividad) {
        String actividadLimpia = nuevaActividad.trim();
        if (CELDA_VACIA.equals(valorActual)) {
            return actividadLimpia;
        }
        return valorActual + SEPARADOR_ACTIVIDADES + actividadLimpia;
    }

    public String getFranjaHoraria() {
        return franjaHoraria;
    }

    public String getLunes() {
        return lunes;
    }

    public String getMartes() {
        return martes;
    }

    public String getMiercoles() {
        return miercoles;
    }

    public String getJueves() {
        return jueves;
    }

    public String getViernes() {
        return viernes;
    }

    public String getSabado() {
        return sabado;
    }

    public String getDomingo() {
        return domingo;
    }
}
