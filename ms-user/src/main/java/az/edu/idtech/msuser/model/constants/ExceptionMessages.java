package az.edu.idtech.msuser.model.constants;

public final class ExceptionMessages {

    private ExceptionMessages() {}

    public static final String UNEXPECTED_ERROR = "Unexpected error";
    public static final String MALFORMED_REQUEST = "Request body is malformed or contains invalid values";
    public static final String INVALID_CREDENTIALS_OR_TOKEN = "Invalid credentials or token";
    public static final String EMAIL_IN_USE = "Email already in use: %s";
    public static final String USERNAME_TAKEN = "Username already taken: %s";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String REFRESH_TOKEN_INVALID = "Refresh token is invalid or expired";
    public static final String REFRESH_TOKEN_NOT_RECOGNIZED = "Refresh token not recognized";
    public static final String REFRESH_TOKEN_NO_LONGER_VALID = "Refresh token is no longer valid";

}

