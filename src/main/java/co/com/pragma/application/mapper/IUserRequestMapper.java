package co.com.pragma.application.mapper;

import co.com.pragma.application.dto.request.CustomerRequestDto;
import co.com.pragma.application.dto.request.EmployeeRequestDto;
import co.com.pragma.application.dto.request.OwnerRequestDto;
import co.com.pragma.domain.model.UserModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IUserRequestMapper {
    UserModel toUserModel(OwnerRequestDto ownerRequestDto);
    UserModel toUserModel(EmployeeRequestDto employeeRequestDto);
    UserModel toUserModel(CustomerRequestDto customerRequestDto);
}