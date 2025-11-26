package co.com.pragma.domain.usecase;


import co.com.pragma.domain.exception.NoDataFoundException;
import co.com.pragma.domain.validation.OwnerValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*; // Para assertThrows, assertEquals, etc.

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*; // Para when, verify, anyString, any, etc.

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.domain.spi.IPasswordEncryptPort;

import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class CreateOwnerUseCaseTest {

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncryptPort passwordEncryptPort;
    @Mock
    private OwnerValidator ownerValidator;
    @Mock
    private IRolePersistencePort rolePersistencePort;

    private CreateOwnerUseCase createOwnerUseCase;

    @BeforeEach
    void setUp() {
        createOwnerUseCase = new CreateOwnerUseCase(
                userPersistencePort,
                passwordEncryptPort,
                ownerValidator,
                rolePersistencePort
        );
    }

    @Test
    void deberiaGuardarUsuarioCorrectamente() {

        UserModel userToSave = new UserModel();
        userToSave.setName("Test");
        userToSave.setEmail("test@example.com");
        userToSave.setRole("PROPIETARIO");
        userToSave.setPassword("password123");
        userToSave.setBirthDate(LocalDate.of(1990, 1, 1));

        doNothing().when(ownerValidator).validate(any(UserModel.class));
        when(userPersistencePort.existsByEmail("test@example.com")).thenReturn(false);
        when(rolePersistencePort.getRoleIdByName("PROPIETARIO")).thenReturn(2L);
        when(passwordEncryptPort.encrypt("password123")).thenReturn("hashedPassword");
        when(userPersistencePort.saveUser(any(UserModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserModel savedUser = createOwnerUseCase.saveOwner(userToSave);

        assertNotNull(savedUser);
        assertEquals(2L, savedUser.getIdRol());
        assertEquals("hashedPassword", savedUser.getPassword());

        verify(ownerValidator, times(1)).validate(userToSave);
        verify(userPersistencePort, times(1)).existsByEmail("test@example.com");
        verify(rolePersistencePort, times(1)).getRoleIdByName("PROPIETARIO");
        verify(passwordEncryptPort, times(1)).encrypt("password123");
        verify(userPersistencePort, times(1)).saveUser(userToSave);
    }


    @Test
    void deberiaLanzarExcepcionSiEmailExiste() {

        UserModel userToSave = new UserModel();
        userToSave.setEmail("test@example.com");

        doNothing().when(ownerValidator).validate(any(UserModel.class));
        when(userPersistencePort.existsByEmail("test@example.com")).thenReturn(true);

        DomainException exception = assertThrows(DomainException.class, () -> {
            createOwnerUseCase.saveOwner(userToSave);
        });

        assertEquals("Usuario ya existe", exception.getMessage());

        verify(ownerValidator, times(1)).validate(any(UserModel.class));
        verify(userPersistencePort, times(1)).existsByEmail("test@example.com");
        verify(rolePersistencePort, never()).getRoleIdByName(anyString());
        verify(userPersistencePort, never()).saveUser(any(UserModel.class));
    }


    @Test
    void deberiaLanzarExcepcionSiRolNoExisteEnBD() {

        UserModel userToSave = new UserModel();
        userToSave.setEmail("test@example.com");
        userToSave.setRole("ROL_INVENTADO");

        doNothing().when(ownerValidator).validate(any(UserModel.class));
        when(userPersistencePort.existsByEmail(anyString())).thenReturn(false);

        when(rolePersistencePort.getRoleIdByName("ROL_INVENTADO")).thenReturn(null);

        DomainException exception = assertThrows(DomainException.class, () -> {
            createOwnerUseCase.saveOwner(userToSave);
        });

        assertEquals("Rol no encontrado en base de datos: ROL_INVENTADO", exception.getMessage());

        verify(ownerValidator).validate(any(UserModel.class));
        verify(userPersistencePort).existsByEmail(anyString());
        verify(rolePersistencePort).getRoleIdByName("ROL_INVENTADO");
        verify(passwordEncryptPort, never()).encrypt(anyString());
        verify(userPersistencePort, never()).saveUser(any(UserModel.class));
    }

    @Test
    void deberiaLanzarExcepcionSiValidacionFalla() {

        UserModel userToSave = new UserModel();

        doThrow(new DomainException("Usuario es menor de edad"))
            .when(ownerValidator).validate(any(UserModel.class));

        DomainException exception = assertThrows(DomainException.class, () -> {
            createOwnerUseCase.saveOwner(userToSave);
        });

        assertEquals("Usuario es menor de edad", exception.getMessage());

        verify(ownerValidator).validate(any(UserModel.class));
        verify(userPersistencePort, never()).existsByEmail(anyString());
        verify(rolePersistencePort, never()).getRoleIdByName(anyString());
        verify(userPersistencePort, never()).saveUser(any(UserModel.class));
    }

    @Test
    void deberiaObtenerUsuarioPorIdCorrectamente() {
        Long userId = 1L;
        UserModel userMock = new UserModel();
        userMock.setId(userId);
        userMock.setName("Test User");

        when(userPersistencePort.findUserById(userId)).thenReturn(userMock);

        UserModel foundUser = createOwnerUseCase.getUserById(userId);

        assertNotNull(foundUser);
        assertEquals(userId, foundUser.getId());
        assertEquals("Test User", foundUser.getName());

        verify(userPersistencePort, times(1)).findUserById(userId);
    }

    @Test
    void deberiaLanzarExcepcionSiUsuarioPorIdNoEncontrado() {
        Long userId = 99L;

        when(userPersistencePort.findUserById(userId)).thenReturn(null);

        NoDataFoundException exception = assertThrows(NoDataFoundException.class, () -> {
            createOwnerUseCase.getUserById(userId);
        });

        assertEquals("Usuario no encontrado con ID: " + userId, exception.getMessage());

        verify(userPersistencePort, times(1)).findUserById(userId);
    }
}