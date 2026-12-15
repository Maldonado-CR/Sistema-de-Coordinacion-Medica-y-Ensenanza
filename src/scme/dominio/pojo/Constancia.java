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
public class Constancia {
    
    private int idConstancia;
    private String nombreArchivo;
    private String rutaArchivo;
    private Timestamp fechaCarga;
    private String estatusValidacion;
    private String comentarios;
    private Timestamp fechaRevision;
    private int idInscripcion;
    private Integer idUsuarioRevisor;
    private String nombreEstudiante;
    private String correoEstudiante;
    private String nombreCurso;
    
    public Constancia() {}

    public int getIdConstancia() {
        return idConstancia;
    }

    public void setIdConstancia(int idConstancia) {
        this.idConstancia = idConstancia;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public Timestamp getFechaCarga() {
        return fechaCarga;
    }

    public void setFechaCarga(Timestamp fechaCarga) {
        this.fechaCarga = fechaCarga;
    }

    public String getEstatusValidacion() {
        return estatusValidacion;
    }

    public void setEstatusValidacion(String estatusValidacion) {
        this.estatusValidacion = estatusValidacion;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public Timestamp getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(Timestamp fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public Integer getIdUsuarioRevisor() {
        return idUsuarioRevisor;
    }

    public void setIdUsuarioRevisor(Integer idUsuarioRevisor) {
        this.idUsuarioRevisor = idUsuarioRevisor;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public String getCorreoEstudiante() {
        return correoEstudiante;
    }

    public void setCorreoEstudiante(String correoEstudiante) {
        this.correoEstudiante = correoEstudiante;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    @Override
    public String toString() {
        String estudiante = (nombreEstudiante != null) ? nombreEstudiante : "";
        String curso = (nombreCurso != null) ? nombreCurso : "";
        
        if (!estudiante.isEmpty() && !curso.isEmpty()) {
            return estudiante + " - " + curso; 
        }
        return (nombreArchivo != null) ? nombreArchivo : super.toString();
    }
    
}
