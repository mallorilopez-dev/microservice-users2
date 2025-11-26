package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.CustomerRequestDto;
import co.com.pragma.application.dto.request.EmployeeRequestDto;
import co.com.pragma.application.dto.request.OwnerRequestDto;
import co.com.pragma.application.dto.response.UserResponseDto;

public interface IUserHandler {
    UserResponseDto saveOwner(OwnerRequestDto ownerRequestDto);
    UserResponseDto getUserById(Long id);
    UserResponseDto saveEmployee(EmployeeRequestDto employeeRequestDto);
    UserResponseDto saveCustomer(CustomerRequestDto customerRequestDto);
}
