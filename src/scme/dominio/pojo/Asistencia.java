/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.dominio.pojo;

import java.sql.Timestamp;

/**
 *
 * @author Maria Jose
 */
public class Asistencia {
    
    private int idAsistencia;
    private String tipoRegistro;
    private String origen;
    private Timestamp fechaHora;
    private String motivoExtemporanea;
    private int idEstudiante;
    private Integer idUsuarioAdminRegistro;
    
    public Asistencia() {}

    public int getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public Timestamp getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Timestamp fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getMotivoExtemporanea() {
        return motivoExtemporanea;
    }

    public void setMotivoExtemporanea(String motivoExtemporanea) {
        this.motivoExtemporanea = motivoExtemporanea;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public Integer getIdUsuarioAdminRegistro() {
        return idUsuarioAdminRegistro;
    }

    public void setIdUsuarioAdminRegistro(Integer idUsuarioAdminRegistro) {
        this.idUsuarioAdminRegistro = idUsuarioAdminRegistro;
    }
}
