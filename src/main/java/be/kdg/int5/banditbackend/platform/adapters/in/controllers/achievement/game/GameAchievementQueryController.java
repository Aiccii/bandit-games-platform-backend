package be.kdg.int5.banditbackend.platform.adapters.in.controllers.achievement.game;

import be.kdg.int5.banditbackend.platform.adapters.in.response.achievement.GameAchievementResponseDto;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.read.LoadAllGameAchievementsCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.read.LoadAllGameAchievementsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Game Achievement Query Controller", description = "Endpoints for querying game achievements")
public class GameAchievementQueryController {

    private final LoadAllGameAchievementsUseCase loadAllGameAchievementsUseCase;

    public GameAchievementQueryController(LoadAllGameAchievementsUseCase loadAllGameAchievementsUseCase) {
        this.loadAllGameAchievementsUseCase = loadAllGameAchievementsUseCase;
    }

    @Operation(
            summary = "Get all achievements for a game",
            description = "Retrieves a list of all achievements for a specific game"
    )
    @ApiResponse(responseCode = "200", description = "List of game achievements returned successfully")
    @GetMapping("/games/{gameId}/achievements")
    public ResponseEntity<List<GameAchievementResponseDto>> getAllGameAchievements(
            @PathVariable UUID gameId) {

        log.info("Loading all achievements for game: {}", gameId);

        List<GameAchievement> achievements = loadAllGameAchievementsUseCase.allGameAchievements(
                new LoadAllGameAchievementsCommand(new GameId(gameId))
        );

        return ResponseEntity.ok(GameAchievementResponseDto.fromDomain(achievements));
    }
}
