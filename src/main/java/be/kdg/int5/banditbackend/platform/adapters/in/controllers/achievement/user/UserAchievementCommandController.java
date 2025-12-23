package be.kdg.int5.banditbackend.platform.adapters.in.controllers.achievement.user;

import be.kdg.int5.banditbackend.platform.adapters.in.response.achievement.UnlockAchievementResponseDto;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementResult;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "User Achievement Command Controller", description = "Endpoints for creating, updating, and deleting User Achievements")
public class UserAchievementCommandController {

    private final UnlockAchievementUseCase unlockAchievementUseCase;

    public UserAchievementCommandController(UnlockAchievementUseCase unlockAchievementUseCase) {
        this.unlockAchievementUseCase = unlockAchievementUseCase;
    }

    @Operation(
            summary = "Unlock an achievement for a user",
            description = "Unlocks a specific achievement for a user. This operation is idempotent - duplicate unlocks are ignored."
    )
    @ApiResponse(responseCode = "200", description = "Achievement unlocked successfully (or already unlocked)")
    @ApiResponse(responseCode = "201", description = "Achievement newly unlocked")
    @PostMapping("/users/{userId}/achievements/{achievementId}/unlock")
    public ResponseEntity<UnlockAchievementResponseDto> unlockAchievement(
            @PathVariable UUID userId,
            @PathVariable UUID achievementId) {

        log.info("Unlocking achievement {} for user {}", achievementId, userId);

        UnlockAchievementResult result = unlockAchievementUseCase.unlockAchievement(
                new UnlockAchievementCommand(
                        new UserId(userId),
                        AchievementId.of(achievementId)
                )
        );

        UnlockAchievementResponseDto response = UnlockAchievementResponseDto.fromResult(result);

        // Return 200 if already unlocked (idempotent), 201 if newly created
        if (result.alreadyUnlocked()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
    }

}
