package be.kdg.int5.banditbackend.core.achievement;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.platform.core.achievement.evaluation.AchievementCriteriaEvaluator;
import be.kdg.int5.banditbackend.platform.core.achievement.evaluation.AchievementEvaluationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("AchievementCriteriaEvaluator Tests")
class AchievementCriteriaEvaluatorTest {

    private AchievementCriteriaEvaluator evaluator;
    private UUID playerId;
    private UUID gameId;

    @BeforeEach
    void setUp() {
        evaluator = new AchievementCriteriaEvaluator();
        playerId = UUID.randomUUID();
        gameId = UUID.randomUUID();
    }

    private AchievementEvaluationContext createContext(
            GameResult result, String gameMode, String aiDifficulty,
            int moveCount, int totalWins, int currentStreak) {
        return new AchievementEvaluationContext(
                playerId, gameId, gameMode, result,
                aiDifficulty, moveCount, totalWins, currentStreak
        );
    }

    @Nested
    @DisplayName("Wins Criteria Tests")
    class WinsCriteriaTests {

        @Test
        @DisplayName("Should satisfy 'wins >= 1' with 1 win")
        void shouldSatisfyWinsGte1With1Win() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate("wins >= 1", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should satisfy 'wins >= 5' with 5 wins")
        void shouldSatisfyWinsGte5With5Wins() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 5, 1
            );

            boolean result = evaluator.evaluate("wins >= 5", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should satisfy 'wins >= 5' with more than 5 wins")
        void shouldSatisfyWinsGte5WithMoreWins() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 10, 1
            );

            boolean result = evaluator.evaluate("wins >= 5", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should NOT satisfy 'wins >= 5' with fewer than 5 wins")
        void shouldNotSatisfyWinsGte5WithFewerWins() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 3, 1
            );

            boolean result = evaluator.evaluate("wins >= 5", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle criteria with extra spaces")
        void shouldHandleCriteriaWithExtraSpaces() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 10, 1
            );

            boolean result = evaluator.evaluate("wins  >=  10", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should be case insensitive")
        void shouldBeCaseInsensitive() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 5, 1
            );

            boolean result = evaluator.evaluate("WINS >= 5", context);

            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("Streak Criteria Tests")
    class StreakCriteriaTests {

        @Test
        @DisplayName("Should satisfy 'streak >= 3' with 3 streak")
        void shouldSatisfyStreakGte3With3Streak() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 5, 3
            );

            boolean result = evaluator.evaluate("streak >= 3", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should satisfy 'streak >= 3' with higher streak")
        void shouldSatisfyStreakGte3WithHigherStreak() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 10, 5
            );

            boolean result = evaluator.evaluate("streak >= 3", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should NOT satisfy 'streak >= 3' with lower streak")
        void shouldNotSatisfyStreakGte3WithLowerStreak() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 5, 2
            );

            boolean result = evaluator.evaluate("streak >= 3", context);

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("Beat Hard AI Criteria Tests")
    class BeatHardAiCriteriaTests {

        @Test
        @DisplayName("Should satisfy 'beat_hard_ai = true' when won against hard AI")
        void shouldSatisfyBeatHardAiWhenWonAgainstHardAi() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvai", "hard", 5, 1, 1
            );

            boolean result = evaluator.evaluate("beat_hard_ai = true", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should NOT satisfy 'beat_hard_ai' when lost against hard AI")
        void shouldNotSatisfyBeatHardAiWhenLost() {
            AchievementEvaluationContext context = createContext(
                    GameResult.LOSS, "pvai", "hard", 5, 0, 0
            );

            boolean result = evaluator.evaluate("beat_hard_ai = true", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should NOT satisfy 'beat_hard_ai' in PvP mode")
        void shouldNotSatisfyBeatHardAiInPvpMode() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate("beat_hard_ai = true", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should NOT satisfy 'beat_hard_ai' when won against easy AI")
        void shouldNotSatisfyBeatHardAiWithEasyAi() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvai", "easy", 5, 1, 1
            );

            boolean result = evaluator.evaluate("beat_hard_ai = true", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should NOT satisfy 'beat_hard_ai' when won against medium AI")
        void shouldNotSatisfyBeatHardAiWithMediumAi() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvai", "medium", 5, 1, 1
            );

            boolean result = evaluator.evaluate("beat_hard_ai = true", context);

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("Min Moves Win Criteria Tests")
    class MinMovesWinCriteriaTests {

        @Test
        @DisplayName("Should satisfy 'min_moves_win' with exactly 5 moves (TicTacToe minimum)")
        void shouldSatisfyMinMovesWinWith5Moves() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate("min_moves_win = true", context);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should NOT satisfy 'min_moves_win' with more than 5 moves")
        void shouldNotSatisfyMinMovesWinWithMoreMoves() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 7, 1, 1
            );

            boolean result = evaluator.evaluate("min_moves_win = true", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should NOT satisfy 'min_moves_win' when game was lost")
        void shouldNotSatisfyMinMovesWinWhenLost() {
            AchievementEvaluationContext context = createContext(
                    GameResult.LOSS, "pvp", null, 5, 0, 0
            );

            boolean result = evaluator.evaluate("min_moves_win = true", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should NOT satisfy 'min_moves_win' when game was draw")
        void shouldNotSatisfyMinMovesWinWhenDraw() {
            AchievementEvaluationContext context = createContext(
                    GameResult.DRAW, "pvp", null, 9, 0, 0
            );

            boolean result = evaluator.evaluate("min_moves_win = true", context);

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should return false for null criteria")
        void shouldReturnFalseForNullCriteria() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate(null, context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false for empty criteria")
        void shouldReturnFalseForEmptyCriteria() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate("", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false for blank criteria")
        void shouldReturnFalseForBlankCriteria() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate("   ", context);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false for unknown criteria format")
        void shouldReturnFalseForUnknownCriteria() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            boolean result = evaluator.evaluate("unknown_criteria = value", context);

            assertThat(result).isFalse();
        }

        @ParameterizedTest
        @ValueSource(strings = {"wins > 5", "wins = 5", "wins < 5", "wins != 5"})
        @DisplayName("Should return false for unsupported operators")
        void shouldReturnFalseForUnsupportedOperators(String criteria) {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 10, 1
            );

            boolean result = evaluator.evaluate(criteria, context);

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("AchievementEvaluationContext Tests")
    class ContextTests {

        @Test
        @DisplayName("Should correctly identify win")
        void shouldIdentifyWin() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            assertThat(context.isWin()).isTrue();
        }

        @Test
        @DisplayName("Should correctly identify loss as not win")
        void shouldIdentifyLossAsNotWin() {
            AchievementEvaluationContext context = createContext(
                    GameResult.LOSS, "pvp", null, 5, 0, 0
            );

            assertThat(context.isWin()).isFalse();
        }

        @Test
        @DisplayName("Should correctly identify draw as not win")
        void shouldIdentifyDrawAsNotWin() {
            AchievementEvaluationContext context = createContext(
                    GameResult.DRAW, "pvp", null, 9, 0, 0
            );

            assertThat(context.isWin()).isFalse();
        }

        @Test
        @DisplayName("Should correctly identify PvAI mode")
        void shouldIdentifyPvaiMode() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvai", "hard", 5, 1, 1
            );

            assertThat(context.isPvAi()).isTrue();
        }

        @Test
        @DisplayName("Should correctly identify PvP as not PvAI")
        void shouldIdentifyPvpAsNotPvai() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvp", null, 5, 1, 1
            );

            assertThat(context.isPvAi()).isFalse();
        }

        @Test
        @DisplayName("Should be case insensitive for game mode")
        void shouldBeCaseInsensitiveForGameMode() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "PVAI", "hard", 5, 1, 1
            );

            assertThat(context.isPvAi()).isTrue();
        }

        @Test
        @DisplayName("Should correctly identify hard AI")
        void shouldIdentifyHardAi() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvai", "hard", 5, 1, 1
            );

            assertThat(context.isHardAi()).isTrue();
        }

        @Test
        @DisplayName("Should be case insensitive for AI difficulty")
        void shouldBeCaseInsensitiveForAiDifficulty() {
            AchievementEvaluationContext context = createContext(
                    GameResult.WIN, "pvai", "HARD", 5, 1, 1
            );

            assertThat(context.isHardAi()).isTrue();
        }
    }
}
