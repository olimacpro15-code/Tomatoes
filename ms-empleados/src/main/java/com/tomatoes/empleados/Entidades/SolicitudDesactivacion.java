package com.tomatoes.empleados.Entidades;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "solicitudes_desactivacion")
public class SolicitudDesactivacion {
    @Id
    private String id;
    private String tipoEntidad;
    @Indexed
    private String entidadId;
    private String entidadNombre;
    private String motivo;
    @Indexed
    private EstadoSolicitudDesactivacion estado;
    private String solicitanteId;
    private String solicitanteNombre;
    private LocalDateTime fechaSolicitud;
    private String revisorId;
    private String revisorNombre;
    private LocalDateTime fechaRevision;
    private String observacionRevision;

    public SolicitudDesactivacion() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTipoEntidad() { return tipoEntidad; }
    public void setTipoEntidad(String tipoEntidad) { this.tipoEntidad = tipoEntidad; }
    public String getEntidadId() { return entidadId; }
    public void setEntidadId(String entidadId) { this.entidadId = entidadId; }
    public String getEntidadNombre() { return entidadNombre; }
    public void setEntidadNombre(String entidadNombre) { this.entidadNombre = entidadNombre; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public EstadoSolicitudDesactivacion getEstado() { return estado; }
    public void setEstado(EstadoSolicitudDesactivacion estado) { this.estado = estado; }
    public String getSolicitanteId() { return solicitanteId; }
    public void setSolicitanteId(String solicitanteId) { this.solicitanteId = solicitanteId; }
    public String getSolicitanteNombre() { return solicitanteNombre; }
    public void setSolicitanteNombre(String solicitanteNombre) { this.solicitanteNombre = solicitanteNombre; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public String getRevisorId() { return revisorId; }
    public void setRevisorId(String revisorId) { this.revisorId = revisorId; }
    public String getRevisorNombre() { return revisorNombre; }
    public void setRevisorNombre(String revisorNombre) { this.revisorNombre = revisorNombre; }
    public LocalDateTime getFechaRevision() { return fechaRevision; }
    public void setFechaRevision(LocalDateTime fechaRevision) { this.fechaRevision = fechaRevision; }
    public String getObservacionRevision() { return observacionRevision; }
    public void setObservacionRevision(String observacionRevision) { this.observacionRevision = observacionRevision; }
}
