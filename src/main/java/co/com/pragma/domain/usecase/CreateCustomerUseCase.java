package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.ICustomerServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.Role;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IPasswordEncryptPort;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.domain.validation.CustomerValidator;

public class CreateCustomerUseCase implements ICustomerServicePort {

    private final CustomerValidator customerValidator;
    private final IUserPersistencePort iUserPersistencePort;
    private final IRolePersistencePort iRolePersistencePort;
    private final IPasswordEncryptPort passwordEncryptPort;

    public CreateCustomerUseCase(CustomerValidator customerValidator, IUserPersistencePort iUserPersistencePort, IRolePersistencePort iRolePersistencePort, IPasswordEncryptPort passwordEncryptPort) {
        this.customerValidator = customerValidator;
        this.iUserPersistencePort = iUserPersistencePort;
        this.iRolePersistencePort = iRolePersistencePort;
        this.passwordEncryptPort = passwordEncryptPort;
    }

    @Override
    public UserModel saveCustomer(UserModel userModel) {
        customerValidator.validate(userModel);
        if (iUserPersistencePort.existsByEmail(userModel.getEmail())) {
            throw new DomainException("El cliente ya existe");
        }

        String roleName = userModel.getRole();
        Long idRol = iRolePersistencePort.getRoleIdByName(roleName);

        if (idRol == null) {
            throw new DomainException("Rol no se ha encontrado en base de datos: " + roleName);
        }
        if (!roleName.equals(Role.CLIENTE.name())) {
            throw new DomainException("No es posible crear un usuario con rol diferente a CLIENTE");
        }

        userModel.setIdRol(idRol);

        String encrypted = passwordEncryptPort.encrypt(userModel.getPassword());
        userModel.setPassword(encrypted);
        return iUserPersistencePort.saveUser(userModel);

    }
}
