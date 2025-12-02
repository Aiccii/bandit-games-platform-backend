package be.kdg.int5.banditbackend.platform.adapters.in.response.game;


import be.kdg.int5.banditbackend.platform.adapters.out.game.GameJpaEntity;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;

import java.util.List;
import java.util.UUID;

public record GameResponseDto(
        UUID id,
        String title,
        String description,
        int numberOfPlayers,
        String gameType,
        boolean hasAi,
        List<String> aiLevels
) {

    /**
     * Converts this DTO into a rich domain Game object
     *
     */
    public Game toDomainEntity() {
        return new Game(
                GameId.of(id),
                title(),
                description(),
                numberOfPlayers(),
                gameType(),
                hasAi(),
                aiLevels()
        );
    }

    /** Converts a JPA entity into this DTO */
    public static GameResponseDto fromEntity(GameJpaEntity entity) {
        return new GameResponseDto(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getNumberOfPlayers(),
                entity.getGameType(),
                entity.isHasAi(),
                entity.getAiLevels() != null ? List.copyOf(entity.getAiLevels()) : List.of()
        );
    }

    /** Converts a domain Game object into this DTO */
    public static GameResponseDto fromDomain(Game game) {
        return new GameResponseDto(
                game.getId() != null ? game.getId().uuid() : null,
                game.getTitle(),
                game.getDescription(),
                game.getNumberOfPlayers(),
                game.getGameType(),
                game.isHasAi(),
                game.getAiLevels() != null ? List.copyOf(game.getAiLevels()) : List.of()
        );
    }


    public static List<GameResponseDto> fromDomain(List<Game> games) {
        if (games == null) {
            return List.of();
        }

        return games.stream()
                .map(game -> new GameResponseDto(
                        game.getId() != null ? game.getId().uuid() : null,
                        game.getTitle(),
                        game.getDescription(),
                        game.getNumberOfPlayers(),
                        game.getGameType(),
                        game.isHasAi(),
                        game.getAiLevels() != null ? List.copyOf(game.getAiLevels()) : List.of()
                ))
                .toList();
    }

}

