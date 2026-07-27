package az.edu.idtech.mspayment.exception;

public final class ExceptionMessages {

    public static final String UNEXPECTED_ERROR = "Unexpected error";
    public static final String MALFORMED_REQUEST = "Request body is malformed or contains invalid values";
    public static final String PAYMENT_NOT_FOUND_FOR_ORDER = "No payment was recorded for order %d";
    public static final String BALANCE_NOT_FOUND = "Courier %d has no balance yet";
    public static final String ACCESS_DENIED = "You are not allowed to perform this operation";

    private ExceptionMessages() {
    }
}
