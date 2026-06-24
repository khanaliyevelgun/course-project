package az.edu.idtech.msuser.service;

import az.edu.idtech.msuser.exception.ResourceNotFoundException;
import az.edu.idtech.msuser.mapper.UserMapper;
import az.edu.idtech.msuser.model.dto.response.UserResponse;
import az.edu.idtech.msuser.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
