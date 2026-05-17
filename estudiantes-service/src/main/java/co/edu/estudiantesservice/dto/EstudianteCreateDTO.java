package co.edu.estudiantesservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos para crear o actualizar un estudiante")
public class EstudianteCreateDTO {
    @NotBlank
    @Schema(description = "Nombre del estudiante", example = "Ana")
    private String nombre;
    @NotBlank
    @Schema(description = "Apellido del estudiante", example = "Martínez")
    private String apellido;
    @Email
    @NotBlank
    @Schema(description = "Correo electrónico del estudiante, debe ser único", example = "ana@correo.edu")
    private String email;
    @Min(14)
    @Schema(description = "Edad del estudiante, mínimo 14 años", example = "19")
    private Integer edad;

    public String getNombre() { return nombre; } public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; } public void setApellido(String apellido) { this.apellido = apellido; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public Integer getEdad() { return edad; } public void setEdad(Integer edad) { this.edad = edad; }
}
