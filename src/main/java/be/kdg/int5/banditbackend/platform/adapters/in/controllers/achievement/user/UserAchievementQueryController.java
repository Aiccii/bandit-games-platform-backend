package be.kdg.int5.banditbackend.platform.adapters.in.controllers.achievement.user;

import be.kdg.int5.banditbackend.platform.adapters.in.response.achievement.UserGameAchievementsResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.LoadUserAchievementsForGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.LoadUserAchievementsForGameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.UserGameAchievementsResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "User Achievement Query Controller", description = "Endpoints Querying User Achievements")
public class UserAchievementQueryController {

    private final LoadUserAchievementsForGameUseCase loadUserAchievementsForGameUseCase;

    public UserAchievementQueryController(LoadUserAchievementsForGameUseCase loadUserAchievementsForGameUseCase) {
        this.loadUserAchievementsForGameUseCase = loadUserAchievementsForGameUseCase;
    }

    @Operation(
            summary = "Get user achievements for a game",
            description = "Retrieves all achievements for a specific game, separated into unlocked and locked achievements, with progress percentage"
    )
    @ApiResponse(responseCode = "200", description = "User achievements returned successfully")
    @GetMapping("/users/{userId}/games/{gameId}/achievements")
    public ResponseEntity<UserGameAchievementsResponseDto> getUserAchievementsForGame(
            @PathVariable UUID userId,
            @PathVariable UUID gameId) {

        log.info("Loading achievements for user {} and game {}", userId, gameId);

        UserGameAchievementsResult result = loadUserAchievementsForGameUseCase.loadUserAchievementsForGame(
                new LoadUserAchievementsForGameCommand(new UserId(userId), new GameId(gameId))
        );

        return ResponseEntity.ok(UserGameAchievementsResponseDto.fromResult(result));
    }

}
