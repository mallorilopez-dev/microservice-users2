package co.com.pragma.domain.api;

import co.com.pragma.domain.model.UserModel;

public interface IEmployeeServicePort {
    UserModel saveEmployee(UserModel userModel, Long ownerIdFromToken);
}
