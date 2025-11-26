package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.spi.IRolePersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.RoleEntity;
import co.com.pragma.infrastructure.out.jpa.repository.IRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleJpaAdapter implements IRolePersistencePort {

    private final IRoleRepository roleRepository;

    @Override
    public Long getRoleIdByName(String roleName) {
        return roleRepository.findByNameIgnoreCase(roleName).map(RoleEntity::getId).orElse(null);
    }
}
