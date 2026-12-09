package service;

/**
 * A business rule was violated (invalid input, room no longer available, ...).
 * The message is meant to be shown to the user as is.
 */
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
