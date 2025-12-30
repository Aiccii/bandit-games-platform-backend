package be.kdg.int5.banditbackend.acl.chess.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChessMoveRepository extends JpaRepository<ChessMoveJpaEntity, UUID> {

    List<ChessMoveJpaEntity> findByChessGameSessionIdOrderByMoveNumberAsc(UUID chessGameSessionId);

    boolean existsByChessGameSessionIdAndMoveNumber(UUID chessGameSessionId, int moveNumber);
}
