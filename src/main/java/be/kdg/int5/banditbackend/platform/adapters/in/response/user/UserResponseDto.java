package be.kdg.int5.banditbackend.platform.adapters.in.response.user;


import be.kdg.int5.banditbackend.platform.adapters.out.user.UserJpaEntity;
import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String username,
        String email,
        String givenName,
        String familyName,
        Role role,
        String keycloakId

) {


    /**
     * Converts this DTO into a User object
     *
     */
    public User toDomainEntity() {
        return new User(
                UserId.of(id),
                username(),
                email(),
                givenName(),
                familyName(),
                role(),
                keycloakId()
        );
    }


    /** Converts a JPA entity into a Response DTO */
    public static UserResponseDto fromEntity(UserJpaEntity entity) {
        return new UserResponseDto(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getGivenName(),
                entity.getFamilyName(),
                entity.getRole(),
                entity.getKeycloakId()
        );
    }

    /** Converts a domain User object into this DTO */
    public static UserResponseDto fromDomain(User user) {
        return new UserResponseDto(
                user.getId() != null ? user.getId().uuid() : null,
                user.getUsername(),
                user.getEmail(),
                user.getGivenName(),
                user.getFamilyName(),
                user.getRole(),
                user.getKeycloakId()
        );
    }

    /** Converts a list of domain Users into a list of DTOs */
    public static List<UserResponseDto> fromDomain(List<User> users) {
        if (users == null) {
            return List.of();
        }

        return users.stream()
                .map(UserResponseDto::fromDomain)
                .toList();
    }


    public static List<User> fromJpaEntity(List<UserJpaEntity> users) {
        if (users == null) {
            return List.of();
        }

        return users.stream()
                .map(UserResponseDto::fromEntity)
                .toList().stream().map(UserResponseDto::toDomainEntity).toList();
    }



}
