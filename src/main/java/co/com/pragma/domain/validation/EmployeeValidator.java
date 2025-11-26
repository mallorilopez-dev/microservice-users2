package co.com.pragma.domain.validation;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.UserModel;

import java.util.regex.Pattern;

public class EmployeeValidator {

    private static final String DOCUMENT_REGEX = "^\\d+$";
    private static final String PHONE_REGEX = "^\\+?\\d+$";
    private static final String EMAIL_REGEX = "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$";

    private static final Pattern DOCUMENT_PATTERN = Pattern.compile(DOCUMENT_REGEX);
    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX, Pattern.CASE_INSENSITIVE);

    public void validate(UserModel userModel) {
        if (userModel == null) {
            throw new DomainException("Se requieren datos de usuario");
        }

        validateMandatoryFields(userModel);
        validateDocumentFormat(userModel.getDocument());
        validatePhoneFormat(userModel.getPhone());
        validateEmailFormat(userModel.getEmail());

        if (userModel.getRestaurantId() == null) {
            throw new DomainException("El Id del restaurante es obligatorio");
        }
    }

    private void validateMandatoryFields(UserModel user) {
        if (isNullOrEmpty(user.getName())) {
            throw new DomainException("El nombre es obligatorio");
        }
        if (isNullOrEmpty(user.getLastName())) {
            throw new DomainException("El apellido es obligatorio");
        }
        if (isNullOrEmpty(user.getPassword())) {
            throw new DomainException("La contraseña es obligatoria");
        }
        if (isNullOrEmpty(user.getRole())) {
            throw new DomainException("El rol es obligatorio");
        }
        if (isNullOrEmpty(user.getDocument())) {
            throw new DomainException("El documento es obligatorio");
        }
        if (isNullOrEmpty(user.getPhone())) {
            throw new DomainException("El celular es obligatorio");
        }
        if (isNullOrEmpty(user.getEmail())) {
            throw new DomainException("El correo electrónico es obligatorio");
        }
    }

    private void validateDocumentFormat(String document) {
        if (!DOCUMENT_PATTERN.matcher(document).matches()) {
            throw new DomainException("El documento debe contener solo números");
        }
    }

    private void validatePhoneFormat(String phone) {
        if (phone.length() > 13) {
            throw new DomainException("El celular no puede tener más de 13 caracteres");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new DomainException("Formato de celular inválido. Solo números y un '+' opcional al inicio");
        }
    }

    private void validateEmailFormat(String email) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new DomainException("El formato del correo electrónico es inválido");
        }
    }

    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}