package be.kdg.int5.banditbackend.common.events;

import java.time.LocalDateTime;

public interface TicTacToeEvent {

    LocalDateTime eventTimestamp();

    String correlationId();

}
