package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IOwnerServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.exception.NoDataFoundException;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.domain.spi.IPasswordEncryptPort;
import co.com.pragma.domain.validation.OwnerValidator;


public class CreateOwnerUseCase implements IOwnerServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncryptPort passwordEncryptPort;
    private final OwnerValidator ownerValidator;
    private final IRolePersistencePort rolePersistencePort;

    public CreateOwnerUseCase(IUserPersistencePort userPersistencePort, IPasswordEncryptPort passwordEncryptPort, OwnerValidator ownerValidator, IRolePersistencePort rolePersistencePort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncryptPort = passwordEncryptPort;
        this.ownerValidator = ownerValidator;
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public UserModel saveOwner(UserModel userModel) {
        ownerValidator.validate(userModel);

        if (userPersistencePort.existsByEmail(userModel.getEmail())) {
            throw new DomainException("Usuario ya existe");
        }

        String roleName = userModel.getRole();
        Long idRol = rolePersistencePort.getRoleIdByName(roleName);

        if (idRol == null) {
            throw new DomainException("Rol no encontrado en base de datos: " + roleName);
        }

        userModel.setIdRol(idRol);

        String encrypted = passwordEncryptPort.encrypt(userModel.getPassword());
        userModel.setPassword(encrypted);

        return userPersistencePort.saveUser(userModel);
    }

    @Override
    public UserModel getUserById(Long id) {
        UserModel user = userPersistencePort.findUserById(id);

        if (user == null) {
            throw new NoDataFoundException("Usuario no encontrado con ID: " + id);
        }
        return user;
    }

}
