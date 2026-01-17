package fsm.exceptions;

public class DeadlockException extends RuntimeException {
    public DeadlockException(String message) {
        super(message);
    }
}
