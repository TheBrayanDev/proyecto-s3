package co.edu.cursosservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos para crear o actualizar un curso")
public class CursoCreateDTO {
    @NotBlank
    @Schema(description = "Código único del curso", example = "IS3-001")
    private String codigo;
    @NotBlank
    @Schema(description = "Nombre del curso", example = "Ingeniería de Software III")
    private String nombre;
    @Schema(description = "Descripción detallada del curso", example = "Curso base del programa de ingeniería")
    private String descripcion;
    @Min(1)
    @Schema(description = "Número de créditos del curso, mínimo 1", example = "4")
    private Integer creditos;
    @NotBlank
    @Schema(description = "Nombre del docente responsable del curso", example = "Docente principal")
    private String docenteResponsable;

    public String getCodigo() { return codigo; } public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; } public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getCreditos() { return creditos; } public void setCreditos(Integer creditos) { this.creditos = creditos; }
    public String getDocenteResponsable() { return docenteResponsable; } public void setDocenteResponsable(String docenteResponsable) { this.docenteResponsable = docenteResponsable; }
}
