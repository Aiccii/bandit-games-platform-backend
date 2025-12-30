package be.kdg.int5.banditbackend.acl.chess.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class ChessApiConfig {

    @Value("${chess.api.url:http://localhost:8080}")
    private String chessApiUrl;

    @Value("${chess.frontend.url:http://localhost:3333}")
    private String chessFrontendUrl;

    @Bean
    public RestTemplate chessRestTemplate(RestTemplateBuilder builder) {
        return builder
                .rootUri(chessApiUrl)
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String getChessApiUrl() {
        return chessApiUrl;
    }

    public String getChessFrontendUrl() {
        return chessFrontendUrl;
    }
}
