package co.edu.cursosservice.controller;

import co.edu.cursosservice.api.ApiResponse;
import co.edu.cursosservice.api.ResponseBuilder;
import co.edu.cursosservice.dto.CursoCreateDTO;
import co.edu.cursosservice.dto.CursoDTO;
import co.edu.cursosservice.handler.CursoHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Cursos", description = "Gestión de cursos: crear, consultar, actualizar y eliminar registros de cursos académicos")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoHandler handler;

    public CursoController(CursoHandler handler) {
        this.handler = handler;
    }

    @Operation(
        summary = "Listar todos los cursos",
        description = "Devuelve la lista completa de cursos registrados en el sistema. Requiere autenticación con rol ADMIN, DOCENTE o ESTUDIANTE."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de cursos obtenida exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene un rol autorizado (ADMIN, DOCENTE o ESTUDIANTE)")
    })
    @GetMapping
    public ApiResponse<List<CursoDTO>> listar() {
        return ResponseBuilder.success("Consulta exitosa", handler.listar());
    }

    @Operation(
        summary = "Buscar curso por ID",
        description = "Obtiene la información detallada de un curso específico mediante su identificador único. Requiere autenticación con rol ADMIN, DOCENTE o ESTUDIANTE."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Curso encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Curso no encontrado con el ID proporcionado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene un rol autorizado")
    })
    @GetMapping("/{id}")
    public ApiResponse<CursoDTO> buscarPorId(
            @Parameter(description = "Identificador único del curso", required = true, example = "1")
            @PathVariable("id") Long id) {
        return ResponseBuilder.success("Consulta exitosa", handler.buscarPorId(id));
    }

    @Operation(
        summary = "Crear un nuevo curso",
        description = "Registra un nuevo curso en el sistema. El código del curso debe ser único. Requiere autenticación con rol ADMIN."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Curso creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o código de curso ya registrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    })
    @PostMapping
    public ApiResponse<CursoDTO> crear(@Valid @RequestBody CursoCreateDTO dto) {
        return ResponseBuilder.success("Curso creado", handler.crear(dto));
    }

    @Operation(
        summary = "Actualizar un curso existente",
        description = "Modifica los datos de un curso ya registrado. El código debe seguir siendo único entre los demás cursos. Requiere autenticación con rol ADMIN."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Curso actualizado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o código ya en uso por otro curso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Curso no encontrado con el ID proporcionado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    })
    @PutMapping("/{id}")
    public ApiResponse<CursoDTO> actualizar(
            @Parameter(description = "Identificador único del curso a actualizar", required = true, example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody CursoCreateDTO dto) {
        return ResponseBuilder.success("Curso actualizado", handler.actualizar(id, dto));
    }

    @Operation(
        summary = "Eliminar un curso",
        description = "Elimina permanentemente un curso del sistema por su identificador. Requiere autenticación con rol ADMIN."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Curso eliminado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Curso no encontrado con el ID proporcionado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    })
    @DeleteMapping("/{id}")
    public ApiResponse<Object> eliminar(
            @Parameter(description = "Identificador único del curso a eliminar", required = true, example = "1")
            @PathVariable("id") Long id) {
        handler.eliminar(id);
        return ResponseBuilder.success("Curso eliminado", null);
    }
}