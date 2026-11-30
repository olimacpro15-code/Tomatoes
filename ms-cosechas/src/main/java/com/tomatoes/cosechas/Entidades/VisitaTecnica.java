package com.tomatoes.cosechas.Entidades;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "visitas_tecnicas")
public class VisitaTecnica {
    @Id
    private String id;
    @Indexed
    private String loteId;
    private String loteNombre;
    @Indexed
    private String cosechaId;
    private LocalDate fecha;
    private String hallazgos;
    private String recomendaciones;
    private String tecnicoId;
    private String tecnicoNombre;
    private LocalDateTime fechaRegistro;

    public VisitaTecnica() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLoteId() { return loteId; }
    public void setLoteId(String loteId) { this.loteId = loteId; }
    public String getLoteNombre() { return loteNombre; }
    public void setLoteNombre(String loteNombre) { this.loteNombre = loteNombre; }
    public String getCosechaId() { return cosechaId; }
    public void setCosechaId(String cosechaId) { this.cosechaId = cosechaId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getHallazgos() { return hallazgos; }
    public void setHallazgos(String hallazgos) { this.hallazgos = hallazgos; }
    public String getRecomendaciones() { return recomendaciones; }
    public void setRecomendaciones(String recomendaciones) { this.recomendaciones = recomendaciones; }
    public String getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(String tecnicoId) { this.tecnicoId = tecnicoId; }
    public String getTecnicoNombre() { return tecnicoNombre; }
    public void setTecnicoNombre(String tecnicoNombre) { this.tecnicoNombre = tecnicoNombre; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
