package be.kdg.int5.banditbackend.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQTopology {

    public static final String BANDIT_EVENTS_EXCHANGE = "bandit.events";

    public static final String BANDIT_GAME_ADDED = "game.added";

    // TicTacToe exchanges and queues
    public static final String TICTACTOE_EXCHANGE = "tictactoe.exchange";

    public static final String TICTACTOE_COMMANDS_QUEUE = "tictactoe.commands";
    public static final String TICTACTOE_RESPONSES_QUEUE = "tictactoe.responses";

    // Routing keys
    public static final String TICTACTOE_CREATE_GAME_KEY = "tictactoe.game.create";
    public static final String TICTACTOE_MAKE_MOVE_KEY = "tictactoe.game.move";
    public static final String TICTACTOE_GET_STATE_KEY = "tictactoe.game.state";
    public static final String TICTACTOE_GAME_RESPONSE_KEY = "tictactoe.game.response";


    @Bean
    TopicExchange banditEventsExchange() {
        return ExchangeBuilder
                .topicExchange(BANDIT_EVENTS_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    Queue gameAddedEventsQueue() {
        return QueueBuilder.durable(BANDIT_GAME_ADDED).build();
    }


    @Bean
    Binding bindOrderAccepted() {
        return BindingBuilder.bind(gameAddedEventsQueue())
                .to(banditEventsExchange()).with("platform.*.game.added.v1");
    }

    // TicTacToe topology

    @Bean
    TopicExchange tictactoeExchange() {
        return ExchangeBuilder
                .topicExchange(TICTACTOE_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    Queue tictactoeCommandsQueue() {
        return QueueBuilder
                .durable(TICTACTOE_COMMANDS_QUEUE)
                .build();
    }

    @Bean
    Queue tictactoeResponsesQueue() {
        return QueueBuilder
                .durable(TICTACTOE_RESPONSES_QUEUE)
                .build();
    }

    @Bean
    Binding bindCreateGameCommand() {
        return BindingBuilder
                .bind(tictactoeCommandsQueue())
                .to(tictactoeExchange())
                .with(TICTACTOE_CREATE_GAME_KEY);
    }

    @Bean
    Binding bindMakeMoveCommand() {
        return BindingBuilder
                .bind(tictactoeCommandsQueue())
                .to(tictactoeExchange())
                .with(TICTACTOE_MAKE_MOVE_KEY);
    }

    @Bean
    Binding bindGetStateCommand() {
        return BindingBuilder
                .bind(tictactoeCommandsQueue())
                .to(tictactoeExchange())
                .with(TICTACTOE_GET_STATE_KEY);
    }

    @Bean
    Binding bindTictactoeResponsesToExchange() {
        return BindingBuilder
                .bind(tictactoeResponsesQueue())
                .to(tictactoeExchange())
                .with(TICTACTOE_GAME_RESPONSE_KEY);
    }

}
