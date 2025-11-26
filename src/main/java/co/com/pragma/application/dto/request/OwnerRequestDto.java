package co.com.pragma.application.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
public class OwnerRequestDto {

    @NotBlank
    private String name;

    @NotBlank
    private String lastName;

    @NotBlank
    @Pattern(regexp = "^\\d+$", message = "El documento debe contener solo números")
    private String document;


    @NotBlank(message = "El celular es obligatorio")
    @Size(max = 13, message = "El celular no puede tener más de 13 caracteres")
    @Pattern(regexp = "^\\+?\\d+$", message = "Formato de celular inválido. Solo números y un '+' opcional al inicio")
    private String phone;

    @NotNull
    private LocalDate birthDate;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String role;

}