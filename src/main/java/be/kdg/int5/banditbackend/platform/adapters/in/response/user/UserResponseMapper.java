package be.kdg.int5.banditbackend.platform.adapters.in.response.user;

import be.kdg.int5.banditbackend.platform.adapters.out.user.UserJpaEntity;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserResponseMapper {

    /**
     * maps to the dto from a domain entity
     * @param user the domain entity
     * @return a response dto
     */
    UserResponseDto toResponseDto(User user);

    /**
     * returns a user entity from the jpa entity
     * @param entity the jpa entity
     * @return a domain entity
     */
    User toDomainEntity(UserJpaEntity entity);

    /**
     *
     * @param users
     * @return
     */
    List<UserResponseDto> toResponseList(List<User> users);


    UserResponseDto toResponseFromEntity(UserJpaEntity entity);

}
