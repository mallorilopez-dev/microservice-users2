package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.CustomerRequestDto;
import co.com.pragma.application.dto.request.EmployeeRequestDto;
import co.com.pragma.application.dto.request.OwnerRequestDto;
import co.com.pragma.application.dto.response.UserResponseDto;
import co.com.pragma.application.handler.IUserHandler;
import co.com.pragma.application.mapper.IUserRequestMapper;
import co.com.pragma.application.mapper.IUserResponseMapper;
import co.com.pragma.domain.api.ICustomerServicePort;
import co.com.pragma.domain.api.IEmployeeServicePort;
import co.com.pragma.domain.api.IOwnerServicePort;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.infrastructure.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class UserHandler implements IUserHandler {

    private final IOwnerServicePort userServicePort;
    private final IUserRequestMapper userRequestMapper;
    private final IUserResponseMapper userResponseMapper;
    private final IUserPersistencePort iUserPersistencePort;
    private final IEmployeeServicePort iEmployeeServicePort;
    private final ICustomerServicePort iCustomerServicePort;

    @Override
    public UserResponseDto saveOwner(OwnerRequestDto ownerRequestDto) {
        UserModel userModel = userRequestMapper.toUserModel(ownerRequestDto);
        UserModel savedModel = userServicePort.saveOwner(userModel);
        return userResponseMapper.toResponse(savedModel);
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        UserModel userFound = userServicePort.getUserById(id);
        return userResponseMapper.toResponse(userFound);
    }

    @Override
    public UserResponseDto saveEmployee(EmployeeRequestDto employeeRequestDto) {
        UserModel userModel = userRequestMapper.toUserModel(employeeRequestDto);
        Long userIdFromToken = getUserIdFromToken();
        UserModel savedModel = iEmployeeServicePort.saveEmployee(userModel, userIdFromToken);

        return userResponseMapper.toResponse(savedModel);
    }

    @Override
    public UserResponseDto saveCustomer(CustomerRequestDto customerRequestDto) {
        UserModel userModel = userRequestMapper.toUserModel(customerRequestDto);
        UserModel savedModel = iCustomerServicePort.saveCustomer(userModel);

        return userResponseMapper.toResponse(savedModel);
    }

    private Long getUserIdFromToken() {

        // 1. Obtener el objeto "Principal" del contexto de seguridad
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // 2. Comprobar de qué tipo es
        if (principal instanceof UserDetailsImpl) {
            // 3. (Camino Feliz) Es tu implementación personalizada
            //    Simplemente haz un cast y obtén el ID.
            return ((UserDetailsImpl) principal).getId();

        } else if (principal instanceof UserDetails) {
            // 4. (Plan B) Es el UserDetails por defecto de Spring
            //    El 'username' por defecto es el email.
            String email = ((UserDetails) principal).getUsername();

            // 5. (Ineficiente, pero se alinea con tu flujo inverso)
            //    Tienes que ir a la BD a buscar el ID usando el email.
            UserModel user = iUserPersistencePort.findByEmail(email);
            if (user == null) {
                throw new IllegalStateException("Usuario principal (email) no encontrado en la BD: " + email);
            }
            return user.getId();

        } else if (principal instanceof String) {
            String email = (String) principal;
            UserModel user = iUserPersistencePort.findByEmail(email);
            if (user == null) {
                throw new IllegalStateException("Usuario principal (email) no encontrado en la BD: " + email);
            }
            return user.getId();
        }

        String principalType = (principal == null) ? "null" : principal.getClass().getName();
        throw new IllegalStateException("El 'principal' de autenticación tiene un tipo inesperado: " + principalType);
    }

}
