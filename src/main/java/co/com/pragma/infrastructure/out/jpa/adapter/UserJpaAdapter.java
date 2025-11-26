package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IUserPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.UserEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IUserEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IUserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private final IUserRepository userRepository;
    private final IUserEntityMapper userEntityMapper;

    @Override
    public UserModel saveUser(UserModel userModel) {
        UserEntity userEntity = userRepository.save(userEntityMapper.toEntity(userModel));
        return userEntityMapper.toUserModel(userEntity);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public UserModel findUserById(Long id) {
        return userRepository.findById(id)
                .map(userEntityMapper::toUserModel)
                .orElse(null);
    }

    @Override
    public UserModel findByEmail(String email) {
        UserEntity userEntity = userRepository.findByEmail(email);

        if (userEntity == null) {
            return null;
        }
        return userEntityMapper.toUserModel(userEntity);
    }
}
