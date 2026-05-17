package co.edu.estudiantesservice.controller;

import co.edu.estudiantesservice.api.ApiResponse;
import co.edu.estudiantesservice.api.ResponseBuilder;
import co.edu.estudiantesservice.dto.EstudianteCreateDTO;
import co.edu.estudiantesservice.dto.EstudianteDTO;
import co.edu.estudiantesservice.handler.EstudianteHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Estudiantes", description = "Gestión de estudiantes: crear, consultar, actualizar y eliminar registros de estudiantes")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    private final EstudianteHandler handler;

    public EstudianteController(EstudianteHandler handler) {
        this.handler = handler;
    }

    @Operation(
        summary = "Listar todos los estudiantes",
        description = "Devuelve la lista completa de estudiantes registrados en el sistema. Requiere autenticación con rol ADMIN o DOCENTE."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de estudiantes obtenida exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene el rol requerido (ADMIN o DOCENTE)")
    })
    @GetMapping
    public ApiResponse<List<EstudianteDTO>> listar() {
        return ResponseBuilder.success("Consulta exitosa", handler.listar());
    }

    @Operation(
        summary = "Buscar estudiante por ID",
        description = "Obtiene la información detallada de un estudiante específico mediante su identificador único. Requiere autenticación con rol ADMIN o DOCENTE."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estudiante encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Estudiante no encontrado con el ID proporcionado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene el rol requerido")
    })
    @GetMapping("/{id}")
    public ApiResponse<EstudianteDTO> buscarPorId(
            @Parameter(description = "Identificador único del estudiante", required = true, example = "1")
            @PathVariable("id") Long id) {
        return ResponseBuilder.success("Consulta exitosa", handler.buscarPorId(id));
    }

    @Operation(
        summary = "Crear un nuevo estudiante",
        description = "Registra un nuevo estudiante en el sistema. El correo electrónico debe ser único. Requiere autenticación con rol ADMIN."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estudiante creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o correo electrónico ya registrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    })
    @PostMapping
    public ApiResponse<EstudianteDTO> crear(@Valid @RequestBody EstudianteCreateDTO dto) {
        return ResponseBuilder.success("Estudiante creado", handler.crear(dto));
    }

    @Operation(
        summary = "Actualizar un estudiante existente",
        description = "Modifica los datos de un estudiante ya registrado. El correo electrónico debe seguir siendo único entre los demás estudiantes. Requiere autenticación con rol ADMIN."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estudiante actualizado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o correo electrónico ya en uso por otro estudiante"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Estudiante no encontrado con el ID proporcionado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    })
    @PutMapping("/{id}")
    public ApiResponse<EstudianteDTO> actualizar(
            @Parameter(description = "Identificador único del estudiante a actualizar", required = true, example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody EstudianteCreateDTO dto) {
        return ResponseBuilder.success("Estudiante actualizado", handler.actualizar(id, dto));
    }

    @Operation(
        summary = "Eliminar un estudiante",
        description = "Elimina permanentemente un estudiante del sistema por su identificador. Requiere autenticación con rol ADMIN."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estudiante eliminado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Estudiante no encontrado con el ID proporcionado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    })
    @DeleteMapping("/{id}")
    public ApiResponse<Object> eliminar(
            @Parameter(description = "Identificador único del estudiante a eliminar", required = true, example = "1")
            @PathVariable("id") Long id) {
        handler.eliminar(id);
        return ResponseBuilder.success("Estudiante eliminado", null);
    }
}