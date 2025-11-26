package co.com.pragma.domain.api;

import co.com.pragma.domain.model.UserModel;

public interface IOwnerServicePort {
    UserModel saveOwner(UserModel userModel);
    UserModel getUserById(Long id);
}
