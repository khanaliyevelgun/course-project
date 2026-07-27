package az.edu.idtech.mscourier.model.constants;

public final class ExceptionMessages {

    public static final String UNEXPECTED_ERROR = "Unexpected error";
    public static final String MALFORMED_REQUEST = "Request body is malformed or contains invalid values";
    public static final String COURIER_PHONE_ALREADY_EXISTS = "A courier with phone %s already exists";
    public static final String COURIER_NOT_FOUND = "Courier %d was not found";
    public static final String NO_AVAILABLE_COURIER = "No courier is currently available";
    public static final String ACCESS_DENIED = "You are not allowed to perform this operation";

    private ExceptionMessages() {
    }
}