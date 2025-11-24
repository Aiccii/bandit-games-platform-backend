package be.kdg.int5.banditbackend.platform.adapters.out.user;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
