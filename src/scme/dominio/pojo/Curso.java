/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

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

    public Curso() {
    }

    public Curso(int idCurso, String claveCurso, String nombreCurso, String descripcion, String horario, String periodo, int cupoMaximo, String estatus, Integer idPersonalTutor) {
        this.idCurso = idCurso;
        this.claveCurso = claveCurso;
        this.nombreCurso = nombreCurso;
        this.descripcion = descripcion;
        this.horario = horario;
        this.periodo = periodo;
        this.cupoMaximo = cupoMaximo;
        this.estatus = estatus;
        this.idPersonalTutor = idPersonalTutor;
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
    
    
}
