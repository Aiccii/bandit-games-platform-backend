package be.kdg.int5.banditbackend.platform.core.achievement.evaluation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Evaluates achievement criteria strings against an evaluation context.
 *
 * Supported criteria formats:
 * - "wins >= N" - total wins must be at least N
 * - "streak >= N" - current win streak must be at least N
 * - "beat_hard_ai = true" - must have just beaten hard AI
 * - "min_moves_win = true" - must have won in minimum moves (5 for TicTacToe)
 */
@Component
@Slf4j
public class AchievementCriteriaEvaluator {

    private static final Pattern WINS_PATTERN = Pattern.compile("wins\\s*>=\\s*(\\d+)");
    private static final Pattern STREAK_PATTERN = Pattern.compile("streak\\s*>=\\s*(\\d+)");
    private static final int TICTACTOE_MIN_MOVES = 5;

    /**
     * Evaluates if the given criteria is satisfied by the context.
     *
     * @param criteria the criteria string to evaluate
     * @param context  the evaluation context with player stats
     * @return true if criteria is satisfied, false otherwise
     */
    public boolean evaluate(String criteria, AchievementEvaluationContext context) {
        if (criteria == null || criteria.isBlank()) {
            log.warn("Empty or null criteria provided");
            return false;
        }

        String normalizedCriteria = criteria.toLowerCase().trim();

        // Check wins >= N pattern
        Matcher winsMatcher = WINS_PATTERN.matcher(normalizedCriteria);
        if (winsMatcher.matches()) {
            int requiredWins = Integer.parseInt(winsMatcher.group(1));
            boolean satisfied = context.totalWins() >= requiredWins;
            log.debug("Evaluating 'wins >= {}': totalWins={}, satisfied={}",
                    requiredWins, context.totalWins(), satisfied);
            return satisfied;
        }

        // Check streak >= N pattern
        Matcher streakMatcher = STREAK_PATTERN.matcher(normalizedCriteria);
        if (streakMatcher.matches()) {
            int requiredStreak = Integer.parseInt(streakMatcher.group(1));
            boolean satisfied = context.currentStreak() >= requiredStreak;
            log.debug("Evaluating 'streak >= {}': currentStreak={}, satisfied={}",
                    requiredStreak, context.currentStreak(), satisfied);
            return satisfied;
        }

        // Check beat_hard_ai = true
        if (normalizedCriteria.contains("beat_hard_ai")) {
            boolean satisfied = context.isWin() && context.isPvAi() && context.isHardAi();
            log.debug("Evaluating 'beat_hard_ai': isWin={}, isPvAi={}, isHardAi={}, satisfied={}",
                    context.isWin(), context.isPvAi(), context.isHardAi(), satisfied);
            return satisfied;
        }

        // Check min_moves_win = true
        if (normalizedCriteria.contains("min_moves_win")) {
            boolean satisfied = context.isWin() && context.moveCount() == TICTACTOE_MIN_MOVES;
            log.debug("Evaluating 'min_moves_win': isWin={}, moveCount={}, satisfied={}",
                    context.isWin(), context.moveCount(), satisfied);
            return satisfied;
        }

        log.warn("Unknown criteria format: {}", criteria);
        return false;
    }
}
