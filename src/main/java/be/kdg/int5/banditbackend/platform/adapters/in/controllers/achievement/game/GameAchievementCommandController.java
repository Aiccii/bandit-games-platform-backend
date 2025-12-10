package be.kdg.int5.banditbackend.platform.adapters.in.controllers.achievement.game;

import be.kdg.int5.banditbackend.platform.adapters.in.request.achievement.CreateGameAchievementRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.achievement.GameAchievementResponseDto;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.create.CreateAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.create.CreateAchievementUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Tag(name = "Game Achievement Command Controller", description = "Endpoints for creating, updating, and deleting Game Achievements")
public class GameAchievementCommandController {

    private final CreateAchievementUseCase createAchievementUseCase;

    public GameAchievementCommandController(CreateAchievementUseCase createAchievementUseCase) {
        this.createAchievementUseCase = createAchievementUseCase;
    }


    @Operation(
            summary = "Create a new game achievement",
            description = "Creates a new achievement for a game with the provided achievement information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Game achievement created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid game achievement data provided")
    })
    @PostMapping("/create-game-achievement")
    public ResponseEntity<GameAchievementResponseDto> createGameAchievement(
            @RequestBody CreateGameAchievementRequest request) {

        log.info("Creating game achievement for game: {}", request.gameId());

        GameAchievement gameAchievement = new GameAchievement(
                AchievementId.create(),
                new GameId(request.gameId()),
                request.name(),
                request.description(),
                request.criteria()
        );

        GameAchievement createdAchievement = createAchievementUseCase.createGameAchievement(
                new CreateAchievementCommand(gameAchievement)
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GameAchievementResponseDto.fromDomain(createdAchievement));
    }
}