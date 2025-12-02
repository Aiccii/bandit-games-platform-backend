package be.kdg.int5.banditbackend.platform.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.platform.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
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
