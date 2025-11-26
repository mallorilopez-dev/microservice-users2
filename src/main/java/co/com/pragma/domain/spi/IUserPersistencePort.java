package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.UserModel;

public interface IUserPersistencePort {
    UserModel saveUser(UserModel userModel);
    boolean existsByEmail(String email);
    UserModel findUserById(Long id);
    UserModel findByEmail(String email);
}