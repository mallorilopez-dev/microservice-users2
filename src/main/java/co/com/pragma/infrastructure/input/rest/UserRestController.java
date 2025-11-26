package co.com.pragma.infrastructure.input.rest;

import co.com.pragma.application.dto.request.CustomerRequestDto;
import co.com.pragma.application.dto.request.EmployeeRequestDto;
import co.com.pragma.application.dto.request.OwnerRequestDto;
import co.com.pragma.application.dto.response.UserResponseDto;
import co.com.pragma.application.handler.IUserHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserRestController {
    private final IUserHandler userHandler;

    @Operation(summary = "Agregar un nuevo propietario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Propietario creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (error de validación)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. email ya existe)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping("/owner")
    public ResponseEntity<UserResponseDto> saveOwner(@Valid @RequestBody OwnerRequestDto ownerRequestDto) {
        UserResponseDto response = userHandler.saveOwner(ownerRequestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Obtener un usuario por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado)",
                    content = @Content
            )
    })

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        UserResponseDto userResponseDto = userHandler.getUserById(id);
        return ResponseEntity.ok(userResponseDto);
    }

    @Operation(summary = "Agregar un nuevo empleado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Empleado creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (error de validación)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. email ya existe)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PreAuthorize("hasRole('PROPIETARIO')")
    @PostMapping("/employee")
    public ResponseEntity<UserResponseDto> saveEmployee(@Valid @RequestBody EmployeeRequestDto employeeRequestDto) {
        UserResponseDto response = userHandler.saveEmployee(employeeRequestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Agregar un nuevo cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (error de validación)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. email ya existe)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })

    @PostMapping("/customer")
    public ResponseEntity<UserResponseDto> saveCustomer(@Valid @RequestBody CustomerRequestDto customerRequestDto) {
        UserResponseDto response = userHandler.saveCustomer(customerRequestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
