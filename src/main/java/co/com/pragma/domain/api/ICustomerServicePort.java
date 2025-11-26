package co.com.pragma.domain.api;

import co.com.pragma.domain.model.UserModel;

public interface ICustomerServicePort {
    UserModel saveCustomer(UserModel userModel);
}
