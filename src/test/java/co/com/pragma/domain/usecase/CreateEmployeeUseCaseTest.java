package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.Role;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IPasswordEncryptPort;
import co.com.pragma.domain.spi.IRestaurantClientPort;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.domain.validation.EmployeeValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateEmployeeUseCaseTest {

    @Mock
    private EmployeeValidator employeeValidator;
    @Mock
    private IRestaurantClientPort irestaurantClientPort;
    @Mock
    private IUserPersistencePort iUserPersistencePort;
    @Mock
    private IRolePersistencePort rolePersistencePort;
    @Mock
    private IPasswordEncryptPort passwordEncryptPort;

    private CreateEmployeeUseCase createEmployeeUseCase;

    @BeforeEach
    void setUp() {
        createEmployeeUseCase = new CreateEmployeeUseCase(
                employeeValidator,
                irestaurantClientPort,
                iUserPersistencePort,
                rolePersistencePort,
                passwordEncryptPort
        );
    }

    private UserModel createValidEmployeeModel() {
        UserModel employee = new UserModel();
        employee.setName("Nuevo Empleado");
        employee.setEmail("empleado@test.com");
        employee.setPassword("password123");
        employee.setRole(Role.EMPLEADO.name());
        employee.setRestaurantId(10L);
        return employee;
    }


    private UserModel createValidOwnerModel() {
        UserModel owner = new UserModel();
        owner.setId(1L);
        owner.setRole(Role.PROPIETARIO.name());
        return owner;
    }

    @Test
    void shouldSaveEmployeeCorrectly() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerIdFromToken = 1L;
        UserModel owner = createValidOwnerModel();

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail("empleado@test.com")).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName("EMPLEADO")).thenReturn(3L);
        when(iUserPersistencePort.findUserById(ownerIdFromToken)).thenReturn(owner);
        when(irestaurantClientPort.existsByOwnerIdAndRestaurantId(1L, 10L)).thenReturn(true);
        when(passwordEncryptPort.encrypt("password123")).thenReturn("hashedPassword");
        when(iUserPersistencePort.saveUser(any(UserModel.class))).thenAnswer(i -> i.getArgument(0));

        UserModel savedEmployee = createEmployeeUseCase.saveEmployee(employeeToCreate, ownerIdFromToken);

        assertNotNull(savedEmployee);
        assertEquals(3L, savedEmployee.getIdRol());
        assertEquals(10L, savedEmployee.getRestaurantId());
        assertEquals("hashedPassword", savedEmployee.getPassword());

        verify(employeeValidator, times(1)).validate(employeeToCreate);
        verify(iUserPersistencePort, times(1)).existsByEmail("empleado@test.com");
        verify(rolePersistencePort, times(1)).getRoleIdByName("EMPLEADO");
        verify(iUserPersistencePort, times(1)).findUserById(ownerIdFromToken);
        verify(irestaurantClientPort, times(1)).existsByOwnerIdAndRestaurantId(1L, 10L);
        verify(passwordEncryptPort, times(1)).encrypt("password123");
        verify(iUserPersistencePort, times(1)).saveUser(employeeToCreate);
    }

    @Test
    void shouldThrowExceptionIfValidatorFails() {
        UserModel invalidEmployee = new UserModel();
        Long ownerId = 1L;

        doThrow(new DomainException("El nombre es obligatorio"))
                .when(employeeValidator)
                .validate(invalidEmployee);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(invalidEmployee, ownerId);
        });
        assertEquals("El nombre es obligatorio", ex.getMessage());

        verify(employeeValidator, times(1)).validate(invalidEmployee);
        verify(iUserPersistencePort, never()).existsByEmail(anyString());
    }

    @Test
    void shouldThrowExceptionIfEmailAlreadyExists() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerId = 1L;

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail("empleado@test.com")).thenReturn(true);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("El email del empleado ya está registrado.", ex.getMessage());

        verify(employeeValidator, times(1)).validate(employeeToCreate);
        verify(iUserPersistencePort, times(1)).existsByEmail("empleado@test.com");
        verify(rolePersistencePort, never()).getRoleIdByName(anyString());
    }

    @Test
    void shouldThrowExceptionIfRoleNotFoundInDB() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerId = 1L;

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName("EMPLEADO")).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("Rol no encontrado en base de datos: EMPLEADO", ex.getMessage());

        verify(rolePersistencePort, times(1)).getRoleIdByName("EMPLEADO");
        verify(iUserPersistencePort, never()).findUserById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfRoleIsNotEmployee() {
        UserModel employeeToCreate = createValidEmployeeModel();
        employeeToCreate.setRole(Role.PROPIETARIO.name());
        Long ownerId = 1L;

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName("PROPIETARIO")).thenReturn(2L);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("Solo se permite crear usuarios con rol EMPLEADO.", ex.getMessage());

        verify(rolePersistencePort, times(1)).getRoleIdByName("PROPIETARIO");
        verify(iUserPersistencePort, never()).findUserById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfTokenIdIsNull() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerId = null;

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName(anyString())).thenReturn(3L);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("Debe estar autenticado como Propietario para crear un Empleado.", ex.getMessage());

        verify(rolePersistencePort, times(1)).getRoleIdByName(anyString());
        verify(iUserPersistencePort, never()).findUserById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfCreatorIsNotOwner() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerId = 1L;

        UserModel creator = createValidOwnerModel();
        creator.setRole(Role.CLIENTE.name());

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName(anyString())).thenReturn(3L);
        when(iUserPersistencePort.findUserById(ownerId)).thenReturn(creator);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("El usuario autenticado no existe o no tiene rol de PROPIETARIO.", ex.getMessage());

        verify(iUserPersistencePort, times(1)).findUserById(ownerId);
        verify(irestaurantClientPort, never()).existsByOwnerIdAndRestaurantId(anyLong(), anyLong());
    }

    @Test
    void shouldThrowExceptionIfRestaurantClientFails() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerId = 1L;
        UserModel owner = createValidOwnerModel();

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName(anyString())).thenReturn(3L);
        when(iUserPersistencePort.findUserById(ownerId)).thenReturn(owner);
        when(irestaurantClientPort.existsByOwnerIdAndRestaurantId(1L, 10L)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("Error de comunicación: No se pudo verificar la información del restaurante.", ex.getMessage());

        verify(irestaurantClientPort, times(1)).existsByOwnerIdAndRestaurantId(1L, 10L);
        verify(passwordEncryptPort, never()).encrypt(anyString());
    }

    @Test
    void shouldThrowExceptionIfOwnerDoesNotOwnRestaurant() {
        UserModel employeeToCreate = createValidEmployeeModel();
        Long ownerId = 1L;
        UserModel owner = createValidOwnerModel();

        doNothing().when(employeeValidator).validate(employeeToCreate);
        when(iUserPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName(anyString())).thenReturn(3L);
        when(iUserPersistencePort.findUserById(ownerId)).thenReturn(owner);
        when(irestaurantClientPort.existsByOwnerIdAndRestaurantId(1L, 10L)).thenReturn(false);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createEmployeeUseCase.saveEmployee(employeeToCreate, ownerId);
        });
        assertEquals("El Propietario (ID: 1) no cumple con requisitos para crear el empleado.", ex.getMessage());

        verify(irestaurantClientPort, times(1)).existsByOwnerIdAndRestaurantId(1L, 10L);
        verify(passwordEncryptPort, never()).encrypt(anyString());
    }
}