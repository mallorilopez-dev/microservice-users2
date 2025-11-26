package co.com.pragma.infrastructure.configuration;

import co.com.pragma.domain.api.ICustomerServicePort;
import co.com.pragma.domain.api.IOwnerServicePort;
import co.com.pragma.domain.api.IEmployeeServicePort;

import co.com.pragma.domain.usecase.CreateCustomerUseCase;
import co.com.pragma.domain.usecase.CreateOwnerUseCase;
import co.com.pragma.domain.usecase.CreateEmployeeUseCase;

import co.com.pragma.domain.validation.CustomerValidator;
import co.com.pragma.domain.validation.OwnerValidator;
import co.com.pragma.domain.validation.EmployeeValidator;

import co.com.pragma.domain.spi.IPasswordEncryptPort;
import co.com.pragma.domain.spi.IRestaurantClientPort;
import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.domain.spi.IUserPersistencePort;

import co.com.pragma.infrastructure.out.feign.adapter.RestaurantClientAdapter;
import co.com.pragma.infrastructure.out.feign.client.IRestaurantFeignClient;
import co.com.pragma.infrastructure.out.jpa.adapter.BCryptPasswordEncryptor;
import co.com.pragma.infrastructure.out.jpa.adapter.RoleJpaAdapter;
import co.com.pragma.infrastructure.out.jpa.adapter.UserJpaAdapter;
import co.com.pragma.infrastructure.out.jpa.mapper.IUserEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IRoleRepository;
import co.com.pragma.infrastructure.out.jpa.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final IUserRepository userRepository;
    private final IUserEntityMapper userEntityMapper;
    private final BCryptPasswordEncryptor bCryptPasswordEncryptor;
    private final IRoleRepository roleRepository;
    private final IRestaurantFeignClient iRestaurantFeignClient;

    @Bean
    public IUserPersistencePort userPersistencePort() {
        return new UserJpaAdapter(userRepository, userEntityMapper);
    }

    @Bean
    public IRolePersistencePort rolePersistencePort() {
        return new RoleJpaAdapter(roleRepository);
    }

    @Bean
    public IRestaurantClientPort restaurantClientPort() {
        return new RestaurantClientAdapter(iRestaurantFeignClient);
    }

    @Bean
    public IPasswordEncryptPort passwordEncryptPort() {
        return bCryptPasswordEncryptor;
    }

    @Bean
    public OwnerValidator ownerValidator() {
        return new OwnerValidator();
    }

    @Bean
    public IOwnerServicePort ownerServicePort() {
        return new CreateOwnerUseCase(
                userPersistencePort(),
                passwordEncryptPort(),
                ownerValidator(),
                rolePersistencePort()
        );
    }

    @Bean
    public EmployeeValidator employeeValidator() {
        return new EmployeeValidator();
    }

    @Bean
    public IEmployeeServicePort employeeServicePort() {
        return new CreateEmployeeUseCase(
                employeeValidator(),
                restaurantClientPort(),
                userPersistencePort(),
                rolePersistencePort(),
                passwordEncryptPort()
        );
    }

    @Bean
    public CustomerValidator customerValidator() {
        return new CustomerValidator();
    }
    @Bean
    public ICustomerServicePort customerServicePort() {
        return new CreateCustomerUseCase(
                customerValidator(),
                userPersistencePort(),
                rolePersistencePort(),
                passwordEncryptPort()
        );
    }
}