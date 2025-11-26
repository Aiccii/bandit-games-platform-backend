package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {
    User findUserJpaEntityByEmail(String email);

    Optional<UserJpaEntity> findByKeycloakId(String keycloakId);
}
