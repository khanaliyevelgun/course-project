package az.edu.idtech.msuser.model.dto.response;

public record UserResponse(
        String username,
        String email,
        String firstname,
        String lastname,
        String role
) {
}
