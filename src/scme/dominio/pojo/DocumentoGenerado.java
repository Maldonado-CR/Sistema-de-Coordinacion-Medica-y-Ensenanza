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
public class DocumentoGenerado {
    
    private int idDocumento;
    private String tipoOficio;
    private String nombreArchivo;
    private String rutaArchivo;
    private Timestamp fechaEmision;
    private Integer idEstudiante;
    private int idUsuarioGenerador;
    
    public DocumentoGenerado() {}

    public DocumentoGenerado(int idDocumento, String tipoOficio, String nombreArchivo, 
            String rutaArchivo, Timestamp fechaEmision, Integer idEstudiante, int idUsuarioGenerador) {
        this.idDocumento = idDocumento;
        this.tipoOficio = tipoOficio;
        this.nombreArchivo = nombreArchivo;
        this.rutaArchivo = rutaArchivo;
        this.fechaEmision = fechaEmision;
        this.idEstudiante = idEstudiante;
        this.idUsuarioGenerador = idUsuarioGenerador;
    }

    public int getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(int idDocumento) {
        this.idDocumento = idDocumento;
    }

    public String getTipoOficio() {
        return tipoOficio;
    }

    public void setTipoOficio(String tipoOficio) {
        this.tipoOficio = tipoOficio;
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

    public Timestamp getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(Timestamp fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public Integer getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(Integer idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public int getIdUsuarioGenerador() {
        return idUsuarioGenerador;
    }

    public void setIdUsuarioGenerador(int idUsuarioGenerador) {
        this.idUsuarioGenerador = idUsuarioGenerador;
    }
    
}
