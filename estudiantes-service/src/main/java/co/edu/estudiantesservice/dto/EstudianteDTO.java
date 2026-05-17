package co.edu.estudiantesservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un estudiante registrado en el sistema")
public class EstudianteDTO {
    @Schema(description = "Identificador único del estudiante", example = "1")
    private Long id;
    @Schema(description = "Nombre del estudiante", example = "Ana")
    private String nombre;
    @Schema(description = "Apellido del estudiante", example = "Martínez")
    private String apellido;
    @Schema(description = "Correo electrónico del estudiante", example = "ana@correo.edu")
    private String email;
    @Schema(description = "Edad del estudiante", example = "19")
    private Integer edad;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; } public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; } public void setApellido(String apellido) { this.apellido = apellido; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public Integer getEdad() { return edad; } public void setEdad(Integer edad) { this.edad = edad; }
}
