package be.kdg.int5.banditbackend.game.adapters.out.tictactoe;

import be.kdg.int5.banditbackend.common.events.GameStateReceivedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class TicTacToeResponseHandler {

    private final ConcurrentHashMap<String, CompletableFuture<GameStateReceivedEvent>> pendingRequests =
            new ConcurrentHashMap<>();

    private static final long DEFAULT_TIMEOUT_SECONDS = 30;

    /**
     * registers a pending request with the given correlation id
     *
     * @param correlationId unique id for the request
     * @return a completable future that will be completed when response arrives
     */
    public CompletableFuture<GameStateReceivedEvent> registerPendingRequest(String correlationId) {
        CompletableFuture<GameStateReceivedEvent> future = new CompletableFuture<>();
        pendingRequests.put(correlationId, future);
        log.debug("Registered pending request with correlationId {}", correlationId);
        return future;
    }

    /**
     * completes a pending request with the received response
     *
     * @param event the game state received event
     */
    public void completeRequest(GameStateReceivedEvent event) {
        String correlationId = event.correlationId();
        CompletableFuture<GameStateReceivedEvent> future = pendingRequests.remove(correlationId);

        if (future != null) {
            future.complete(event);
            log.debug("Completed pending request with correlationId {}", correlationId);
        } else {
            log.warn("No pending request found for correlationId {}", correlationId);
        }
    }

    /**
     * waits for a response with the given correlation id
     *
     * @param correlationId unique id for the request
     * @return the game state received event
     * @throws RuntimeException if timeout or interrupted
     */
    public GameStateReceivedEvent waitForResponse(String correlationId) {
        return waitForResponse(correlationId, DEFAULT_TIMEOUT_SECONDS);
    }

    /**
     * waits for a response with the given correlation id and timeout
     *
     * @param correlationId  unique id for the request
     * @param timeoutSeconds timeout in seconds
     * @return the game state received event
     * @throws RuntimeException if timeout or interrupted
     */
    public GameStateReceivedEvent waitForResponse(String correlationId, long timeoutSeconds) {
        CompletableFuture<GameStateReceivedEvent> future = pendingRequests.get(correlationId);

        if (future == null) {
            throw new IllegalStateException("No pending request found for correlationId: " + correlationId);
        }

        try {
            GameStateReceivedEvent event = future.get(timeoutSeconds, TimeUnit.SECONDS);
            pendingRequests.remove(correlationId);
            return event;
        } catch (Exception e) {
            pendingRequests.remove(correlationId);
            log.error("Failed to get response for correlationId {}", correlationId, e);
            throw new RuntimeException("Failed to get response from TicTacToe service", e);
        }
    }

}
