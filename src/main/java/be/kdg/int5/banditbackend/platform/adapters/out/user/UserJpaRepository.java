package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {
    UserJpaEntity findUserJpaEntityByEmail(String email);

    Optional<UserJpaEntity> findByKeycloakId(String keycloakId);

    UserJpaEntity findByUsernameIgnoreCase(String username);

    List<UserJpaEntity> findAllByUsernameContainingIgnoreCase(String username);

    @Query("""
       SELECT u FROM UserJpaEntity u
       WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :term, '%'))
          OR LOWER(u.username) LIKE LOWER(CONCAT('%', :term, '%'))
       """)
    List<UserJpaEntity> findAllByEitherUsernameOrEmail(@Param("term") String term);

    List<UserJpaEntity> findAllByEmailContainingIgnoreCase(String email);
}
