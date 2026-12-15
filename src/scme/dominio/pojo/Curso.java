/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author cinth
 */
public class Curso {
 
    private int idCurso;
    private String claveCurso;
    private String nombreCurso;
    private String descripcion;
    private String horario;
    private String periodo;
    private int cupoMaximo;
    private String estatus;
    private Integer idPersonalTutor;
    private static final String SEPARADOR_CLAVE_NOMBRE = " - ";
    private static final String CADENA_VACIA = "";

    public Curso() {
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getClaveCurso() {
        return claveCurso;
    }

    public void setClaveCurso(String claveCurso) {
        this.claveCurso = claveCurso;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    public void setCupoMaximo(int cupoMaximo) {
        this.cupoMaximo = cupoMaximo;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public Integer getIdPersonalTutor() {
        return idPersonalTutor;
    }

    public void setIdPersonalTutor(Integer idPersonalTutor) {
        this.idPersonalTutor = idPersonalTutor;
    }
    
    private List<HorarioCurso> horarios = new ArrayList<HorarioCurso>();

    public List<HorarioCurso> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<HorarioCurso> horarios) {
        this.horarios = (horarios != null) ? horarios : new ArrayList<HorarioCurso>();
    }

    @Override
    public String toString() {
        String clave = (claveCurso != null) ? claveCurso : CADENA_VACIA;
        String nombre = (nombreCurso != null) ? nombreCurso : CADENA_VACIA;
        return clave + SEPARADOR_CLAVE_NOMBRE +  nombre;
    }
    
}
