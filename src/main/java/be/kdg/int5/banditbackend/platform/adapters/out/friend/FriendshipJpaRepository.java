package be.kdg.int5.banditbackend.platform.adapters.out.friend;

import be.kdg.int5.banditbackend.platform.adapters.out.user.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FriendshipJpaRepository extends JpaRepository<FriendshipJpaEntity, UUID> {
    List<FriendshipJpaEntity> findAllByUserId(UUID userId);


}
