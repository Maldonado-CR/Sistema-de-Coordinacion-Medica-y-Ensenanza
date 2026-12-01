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
    
    public Constancia() {}

    public Constancia(int idConstancia, String nombreArchivo, String rutaArchivo, 
            Timestamp fechaCarga, String estatusValidacion, String comentarios, 
            Timestamp fechaRevision, int idInscripcion, Integer idUsuarioRevisor) {
        this.idConstancia = idConstancia;
        this.nombreArchivo = nombreArchivo;
        this.rutaArchivo = rutaArchivo;
        this.fechaCarga = fechaCarga;
        this.estatusValidacion = estatusValidacion;
        this.comentarios = comentarios;
        this.fechaRevision = fechaRevision;
        this.idInscripcion = idInscripcion;
        this.idUsuarioRevisor = idUsuarioRevisor;
    }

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
    
    
}
