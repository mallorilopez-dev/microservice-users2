package co.com.pragma.infrastructure.out.jpa.mapper;

import co.com.pragma.domain.model.UserModel;
import co.com.pragma.infrastructure.out.jpa.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IUserEntityMapper {
    UserEntity toEntity(UserModel userModel);
    UserModel toUserModel(UserEntity userEntity);
}
