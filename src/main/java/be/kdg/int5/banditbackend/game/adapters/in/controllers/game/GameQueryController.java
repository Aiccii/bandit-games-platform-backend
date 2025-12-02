package be.kdg.int5.banditbackend.game.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.game.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.game.adapters.in.response.game.GameResponseMapper;
import be.kdg.int5.banditbackend.game.adapters.out.game.GameMapper;
import be.kdg.int5.banditbackend.game.domain.game.Game;
import be.kdg.int5.banditbackend.game.port.out.game.LoadGamePort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GameQueryController {

    private final LoadGamePort loadGamePort;

    public GameQueryController(LoadGamePort loadGamePort) {
        this.loadGamePort = loadGamePort;
    }

    @GetMapping("/all-games")
    public ResponseEntity<List<GameResponseDto>> allGames() {
        List<Game> allGames = loadGamePort.loadAllGames();
        List<GameResponseDto> gameResponseDtoList = GameResponseDto.fromDomain(allGames);
        return ResponseEntity.ok(gameResponseDtoList);
    }

}
