package co.edu.cursosservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un curso registrado en el sistema")
public class CursoDTO {
    @Schema(description = "Identificador único del curso", example = "1")
    private Long id;
    @Schema(description = "Código único del curso", example = "IS3-001")
    private String codigo;
    @Schema(description = "Nombre del curso", example = "Ingeniería de Software III")
    private String nombre;
    @Schema(description = "Descripción del curso", example = "Curso base")
    private String descripcion;
    @Schema(description = "Número de créditos del curso", example = "4")
    private Integer creditos;
    @Schema(description = "Nombre del docente responsable", example = "Docente principal")
    private String docenteResponsable;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; } public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; } public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getCreditos() { return creditos; } public void setCreditos(Integer creditos) { this.creditos = creditos; }
    public String getDocenteResponsable() { return docenteResponsable; } public void setDocenteResponsable(String docenteResponsable) { this.docenteResponsable = docenteResponsable; }
}
