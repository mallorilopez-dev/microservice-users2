package co.com.pragma.domain.validation;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.UserModel;
import java.time.LocalDate;
import java.time.Period;


public class OwnerValidator {

    public void validate(UserModel userModel) {
        if (userModel == null) {
            throw new DomainException("Se requieren datos de usuario");
        }

        if (userModel.getBirthDate() == null) {
            throw new DomainException("Se requiere la fecha de nacimiento.");
        }

        int age = Period.between(userModel.getBirthDate(), LocalDate.now()).getYears();
        if (age < 18) {
            throw new DomainException("El usuario debe ser mayor de 18 años.");
        }

    }
}
