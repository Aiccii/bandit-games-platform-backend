package be.kdg.int5.banditbackend.game.core.playerstats.read;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.port.in.playerstats.read.LoadPlayerStatsCommand;
import be.kdg.int5.banditbackend.game.port.in.playerstats.read.LoadPlayerStatsUseCase;
import be.kdg.int5.banditbackend.game.port.in.playerstats.read.PlayerStatsResult;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerGameStatsPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadPlayerStatsUseCaseImpl implements LoadPlayerStatsUseCase {

    private final LoadPlayerGameStatsPort loadPlayerGameStatsPort;

    public LoadPlayerStatsUseCaseImpl(LoadPlayerGameStatsPort loadPlayerGameStatsPort) {
        this.loadPlayerGameStatsPort = loadPlayerGameStatsPort;
    }

    @Override
    public PlayerStatsResult loadPlayerStats(LoadPlayerStatsCommand command) {
        log.debug("Loading player stats for player {} in game {} with mode {}",
                command.playerId(), command.gameId(), command.gameMode());

        List<PlayerGameStats> gameRecords = fetchGameRecords(command);

        if (gameRecords.isEmpty()) {
            log.debug("No game records found for player {} in game {}",
                    command.playerId(), command.gameId());
            return PlayerStatsResult.empty(command.playerId(), command.gameId(), command.gameMode());
        }

        int wins = countByResult(gameRecords, GameResult.WIN);
        int losses = countByResult(gameRecords, GameResult.LOSS);
        int draws = countByResult(gameRecords, GameResult.DRAW);

        log.debug("Player {} has {} wins, {} losses, {} draws in game {}",
                command.playerId(), wins, losses, draws, command.gameId());

        return PlayerStatsResult.of(
                command.playerId(),
                command.gameId(),
                command.gameMode(),
                wins,
                losses,
                draws
        );
    }

    private List<PlayerGameStats> fetchGameRecords(LoadPlayerStatsCommand command) {
        if (command.hasGameModeFilter()) {
            return loadPlayerGameStatsPort.findByPlayerIdAndGameIdAndGameMode(
                    command.playerId(),
                    command.gameId(),
                    command.gameMode()
            );
        }
        return loadPlayerGameStatsPort.findByPlayerIdAndGameId(
                command.playerId(),
                command.gameId()
        );
    }

    private int countByResult(List<PlayerGameStats> records, GameResult targetResult) {
        return (int) records.stream()
                .filter(record -> record.getResult() == targetResult)
                .count();
    }
}
