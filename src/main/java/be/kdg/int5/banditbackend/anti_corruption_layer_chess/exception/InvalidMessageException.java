package be.kdg.int5.banditbackend.anti_corruption_layer_chess.exception;

public class InvalidMessageException extends RuntimeException {
    public InvalidMessageException(String message) {
        super(message);
    }
}
