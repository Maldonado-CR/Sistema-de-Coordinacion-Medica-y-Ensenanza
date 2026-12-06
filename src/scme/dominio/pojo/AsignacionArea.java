/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

/**
 *
 * @author cinth
 */
public class AsignacionArea {
    
    private int idAsignacionArea;
    private String periodo;
    private String fechaInicio;
    private String fechaFin;
    private String estatus;
    private int idEstudiante;
    private String nombreEstudiante;
    private int idArea;
    private String nombreArea;

    public AsignacionArea() {
    }

    public AsignacionArea(int idAsignacionArea, String periodo, String fechaInicio, String fechaFin, String estatus, int idEstudiante, String nombreEstudiante, int idArea, String nombreArea) {
        this.idAsignacionArea = idAsignacionArea;
        this.periodo = periodo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estatus = estatus;
        this.idEstudiante = idEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.idArea = idArea;
        this.nombreArea = nombreArea;
    }

    public int getIdAsignacionArea() {
        return idAsignacionArea;
    }

    public void setIdAsignacionArea(int idAsignacionArea) {
        this.idAsignacionArea = idAsignacionArea;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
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

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public int getIdArea() {
        return idArea;
    }

    public void setIdArea(int idArea) {
        this.idArea = idArea;
    }

    public String getNombreArea() {
        return nombreArea;
    }

    public void setNombreArea(String nombreArea) {
        this.nombreArea = nombreArea;
    } 

}
