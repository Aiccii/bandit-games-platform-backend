package be.kdg.int5.banditbackend.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQTopology {

    public static final String BANDIT_EVENTS_EXCHANGE = "bandit.events";

    public static final String BANDIT_GAME_ADDED = "game.added";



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

}
