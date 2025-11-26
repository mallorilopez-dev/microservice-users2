package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IEmployeeServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.Role;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IPasswordEncryptPort;
import co.com.pragma.domain.spi.IRestaurantClientPort;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.domain.validation.EmployeeValidator;

public class CreateEmployeeUseCase implements IEmployeeServicePort {

    private final EmployeeValidator employeeValidator;
    private final IRestaurantClientPort irestaurantClientPort;
    private final IUserPersistencePort iUserPersistencePort;
    private final IRolePersistencePort rolePersistencePort;
    private final IPasswordEncryptPort passwordEncryptPort;

    public CreateEmployeeUseCase(EmployeeValidator employeeValidator, IRestaurantClientPort irestaurantClientPort, IUserPersistencePort iUserPersistencePort, IRolePersistencePort rolePersistencePort, IPasswordEncryptPort passwordEncryptPort) {
        this.employeeValidator = employeeValidator;
        this.irestaurantClientPort = irestaurantClientPort;
        this.iUserPersistencePort = iUserPersistencePort;
        this.rolePersistencePort = rolePersistencePort;
        this.passwordEncryptPort = passwordEncryptPort;
    }

    @Override
    public UserModel saveEmployee(UserModel userModel, Long ownerIdFromToken) {
        employeeValidator.validate(userModel);

        if (iUserPersistencePort.existsByEmail(userModel.getEmail())) {
            throw new DomainException("El email del empleado ya está registrado.");
        }

        String roleName = userModel.getRole();
        Long idRol = rolePersistencePort.getRoleIdByName(roleName);

        if (idRol == null) {
            throw new DomainException("Rol no encontrado en base de datos: " + roleName);
        }

        if (!roleName.equals(Role.EMPLEADO.name())) {
            throw new DomainException("Solo se permite crear usuarios con rol EMPLEADO.");
        }

        userModel.setIdRol(idRol);

        if (ownerIdFromToken == null) {
            throw new DomainException("Debe estar autenticado como Propietario para crear un Empleado.");
        }

        UserModel creatorUser = iUserPersistencePort.findUserById(ownerIdFromToken);
        if (creatorUser == null || !creatorUser.getRole().equals(Role.PROPIETARIO.name())) {
            throw new DomainException("El usuario autenticado no existe o no tiene rol de PROPIETARIO.");
        }

        Boolean ownerHasRestaurant = irestaurantClientPort.existsByOwnerIdAndRestaurantId(ownerIdFromToken, userModel.getRestaurantId());
        if (ownerHasRestaurant == null) {
            throw new DomainException("Error de comunicación: No se pudo verificar la información del restaurante.");
        }
        if (!ownerHasRestaurant) {
            throw new DomainException("El Propietario (ID: " + ownerIdFromToken + ") no cumple con requisitos para crear el empleado.");
        }

        String encrypted = passwordEncryptPort.encrypt(userModel.getPassword());
        userModel.setPassword(encrypted);

        return iUserPersistencePort.saveUser(userModel);

    }
}
