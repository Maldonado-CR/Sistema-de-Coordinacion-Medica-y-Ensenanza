/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

import java.util.Date;

/**
 *
 * @author Maria Jose
 */
public class AsignacionTutor {
    
    private int idAsignacionTutor;
    private Date fechaInicio;
    private Date fechaFin;
    private String estatus;
    private int idEstudiante;
    private int idPersonalTutor;
    
    public AsignacionTutor() {}

    public int getIdAsignacionTutor() {
        return idAsignacionTutor;
    }

    public void setIdAsignacionTutor(int idAsignacionTutor) {
        this.idAsignacionTutor = idAsignacionTutor;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public int getIdPersonalTutor() {
        return idPersonalTutor;
    }

    public void setIdPersonalTutor(int idPersonalTutor) {
        this.idPersonalTutor = idPersonalTutor;
    }
    
    
}
