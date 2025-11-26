package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.Role;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IPasswordEncryptPort;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.domain.validation.CustomerValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateCustomerUseCaseTest {

    @Mock
    private CustomerValidator customerValidator;
    @Mock
    private IUserPersistencePort iUserPersistencePort;
    @Mock
    private IRolePersistencePort iRolePersistencePort;
    @Mock
    private IPasswordEncryptPort passwordEncryptPort;

    private CreateCustomerUseCase createCustomerUseCase;

    @BeforeEach
    void setUp() {
        createCustomerUseCase = new CreateCustomerUseCase(
                customerValidator,
                iUserPersistencePort,
                iRolePersistencePort,
                passwordEncryptPort
        );
    }

    private UserModel createValidCustomerModel() {
        UserModel userModel = new UserModel();
        userModel.setName("Test Customer");
        userModel.setEmail("customer@test.com");
        userModel.setPassword("password123");
        userModel.setRole(Role.CLIENTE.name());
        userModel.setBirthDate(LocalDate.of(1990, 1, 1));
        return userModel;
    }

    @Test
    void shouldSaveCustomerSuccessfully() {
        UserModel customerToSave = createValidCustomerModel();

        doNothing().when(customerValidator).validate(customerToSave);
        when(iUserPersistencePort.existsByEmail("customer@test.com")).thenReturn(false);
        when(iRolePersistencePort.getRoleIdByName("CLIENTE")).thenReturn(4L);
        when(passwordEncryptPort.encrypt("password123")).thenReturn("hashedPassword");
        when(iUserPersistencePort.saveUser(any(UserModel.class))).thenAnswer(i -> i.getArgument(0));

        UserModel savedCustomer = createCustomerUseCase.saveCustomer(customerToSave);

        assertNotNull(savedCustomer);
        assertEquals(4L, savedCustomer.getIdRol());
        assertEquals("hashedPassword", savedCustomer.getPassword());

        verify(customerValidator, times(1)).validate(customerToSave);
        verify(iUserPersistencePort, times(1)).existsByEmail("customer@test.com");
        verify(iRolePersistencePort, times(1)).getRoleIdByName("CLIENTE");
        verify(passwordEncryptPort, times(1)).encrypt("password123");
        verify(iUserPersistencePort, times(1)).saveUser(customerToSave);
    }

    @Test
    void shouldThrowExceptionWhenValidatorFails() {
        UserModel invalidCustomer = createValidCustomerModel();

        doThrow(new DomainException("El documento debe contener solo números"))
                .when(customerValidator)
                .validate(invalidCustomer);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createCustomerUseCase.saveCustomer(invalidCustomer);
        });

        assertEquals("El documento debe contener solo números", ex.getMessage());

        verify(customerValidator, times(1)).validate(invalidCustomer);
        verify(iUserPersistencePort, never()).existsByEmail(anyString());
        verify(iRolePersistencePort, never()).getRoleIdByName(anyString());
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        UserModel customerToSave = createValidCustomerModel();

        doNothing().when(customerValidator).validate(customerToSave);
        when(iUserPersistencePort.existsByEmail("customer@test.com")).thenReturn(true);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createCustomerUseCase.saveCustomer(customerToSave);
        });

        assertEquals("El cliente ya existe", ex.getMessage());

        verify(customerValidator, times(1)).validate(customerToSave);
        verify(iUserPersistencePort, times(1)).existsByEmail("customer@test.com");
        verify(iRolePersistencePort, never()).getRoleIdByName(anyString());
    }

    @Test
    void shouldThrowExceptionWhenRoleIsNotFoundInDatabase() {
        UserModel customerToSave = createValidCustomerModel();

        doNothing().when(customerValidator).validate(customerToSave);
        when(iUserPersistencePort.existsByEmail("customer@test.com")).thenReturn(false);
        when(iRolePersistencePort.getRoleIdByName("CLIENTE")).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createCustomerUseCase.saveCustomer(customerToSave);
        });

        assertEquals("Rol no se ha encontrado en base de datos: CLIENTE", ex.getMessage());

        verify(customerValidator, times(1)).validate(customerToSave);
        verify(iUserPersistencePort, times(1)).existsByEmail("customer@test.com");
        verify(iRolePersistencePort, times(1)).getRoleIdByName("CLIENTE");
        verify(iUserPersistencePort, never()).saveUser(any(UserModel.class));
    }

    @Test
    void shouldThrowExceptionIfRoleIsNotCustomer() {
        UserModel customerToSave = createValidCustomerModel();
        customerToSave.setRole(Role.PROPIETARIO.name());

        doNothing().when(customerValidator).validate(customerToSave);
        when(iUserPersistencePort.existsByEmail("customer@test.com")).thenReturn(false);
        when(iRolePersistencePort.getRoleIdByName("PROPIETARIO")).thenReturn(2L);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createCustomerUseCase.saveCustomer(customerToSave);
        });

        assertEquals("No es posible crear un usuario con rol diferente a CLIENTE", ex.getMessage());

        verify(customerValidator, times(1)).validate(customerToSave);
        verify(iUserPersistencePort, times(1)).existsByEmail("customer@test.com");
        verify(iRolePersistencePort, times(1)).getRoleIdByName("PROPIETARIO");
        verify(passwordEncryptPort, never()).encrypt(anyString());
        verify(iUserPersistencePort, never()).saveUser(any(UserModel.class));
    }
}