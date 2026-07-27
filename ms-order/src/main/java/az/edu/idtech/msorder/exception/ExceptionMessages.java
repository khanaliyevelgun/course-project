package az.edu.idtech.msorder.exception;

public final class ExceptionMessages {

    public static final String UNEXPECTED_ERROR = "Unexpected error";
    public static final String MALFORMED_REQUEST = "Request body is malformed or contains invalid values";
    public static final String ORDER_NOT_FOUND = "Order %d was not found";
    public static final String ORDER_NOT_OWNED = "Order %d does not belong to the current user";
    public static final String ILLEGAL_TRANSITION = "An order in status %s cannot be moved to %s";
    public static final String NO_AVAILABLE_COURIER = "No courier is currently available, please retry shortly";
    public static final String COURIER_SERVICE_UNAVAILABLE = "The courier service is currently unavailable";
    public static final String ACCESS_DENIED = "You are not allowed to perform this operation";

    private ExceptionMessages() {
    }
}
