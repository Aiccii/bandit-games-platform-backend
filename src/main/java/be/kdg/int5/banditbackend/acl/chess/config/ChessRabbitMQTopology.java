package be.kdg.int5.banditbackend.acl.chess.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChessRabbitMQTopology {

    // Exchange (defined by external Chess game)
    public static final String CHESS_GAME_EXCHANGE = "gameExchange";

    // Queues (Bandit platform consumes)
    public static final String CHESS_GAME_REGISTERED_QUEUE = "bandit.chess.game.registered";
    public static final String CHESS_GAME_CREATED_QUEUE = "bandit.chess.game.created";
    public static final String CHESS_GAME_UPDATED_QUEUE = "bandit.chess.game.updated";
    public static final String CHESS_GAME_ENDED_QUEUE = "bandit.chess.game.ended";
    public static final String CHESS_MOVE_MADE_QUEUE = "bandit.chess.move.made";
    public static final String CHESS_ACHIEVEMENT_QUEUE = "bandit.chess.achievement";

    // Routing keys (from external Chess game documentation)
    public static final String GAME_REGISTERED_KEY = "game.registered";
    public static final String GAME_CREATED_KEY = "game.created";
    public static final String GAME_UPDATED_KEY = "game.player.names.updated";
    public static final String GAME_ENDED_KEY = "game.ended";
    public static final String MOVE_MADE_KEY = "move.made";
    public static final String ACHIEVEMENT_ACQUIRED_KEY = "achievement.acquired";

    // Exchange
    @Bean
    TopicExchange chessGameExchange() {
        return ExchangeBuilder
                .topicExchange(CHESS_GAME_EXCHANGE)
                .durable(true)
                .build();
    }

    // Queues
    @Bean
    Queue chessGameRegisteredQueue() {
        return QueueBuilder.durable(CHESS_GAME_REGISTERED_QUEUE).build();
    }

    @Bean
    Queue chessGameCreatedQueue() {
        return QueueBuilder.durable(CHESS_GAME_CREATED_QUEUE).build();
    }

    @Bean
    Queue chessGameUpdatedQueue() {
        return QueueBuilder.durable(CHESS_GAME_UPDATED_QUEUE).build();
    }

    @Bean
    Queue chessGameEndedQueue() {
        return QueueBuilder.durable(CHESS_GAME_ENDED_QUEUE).build();
    }

    @Bean
    Queue chessMoveQueue() {
        return QueueBuilder.durable(CHESS_MOVE_MADE_QUEUE).build();
    }

    @Bean
    Queue chessAchievementQueue() {
        return QueueBuilder.durable(CHESS_ACHIEVEMENT_QUEUE).build();
    }

    // Bindings
    @Bean
    Binding bindChessGameRegistered() {
        return BindingBuilder
                .bind(chessGameRegisteredQueue())
                .to(chessGameExchange())
                .with(GAME_REGISTERED_KEY);
    }

    @Bean
    Binding bindChessGameCreated() {
        return BindingBuilder
                .bind(chessGameCreatedQueue())
                .to(chessGameExchange())
                .with(GAME_CREATED_KEY);
    }

    @Bean
    Binding bindChessGameUpdated() {
        return BindingBuilder
                .bind(chessGameUpdatedQueue())
                .to(chessGameExchange())
                .with(GAME_UPDATED_KEY);
    }

    @Bean
    Binding bindChessGameEnded() {
        return BindingBuilder
                .bind(chessGameEndedQueue())
                .to(chessGameExchange())
                .with(GAME_ENDED_KEY);
    }

    @Bean
    Binding bindChessMoveMade() {
        return BindingBuilder
                .bind(chessMoveQueue())
                .to(chessGameExchange())
                .with(MOVE_MADE_KEY);
    }

    @Bean
    Binding bindChessAchievementAcquired() {
        return BindingBuilder
                .bind(chessAchievementQueue())
                .to(chessGameExchange())
                .with(ACHIEVEMENT_ACQUIRED_KEY);
    }
}
