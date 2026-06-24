package az.edu.idtech.msuser.repository;

import az.edu.idtech.msuser.model.entity.RefreshTokenEntity;
import az.edu.idtech.msuser.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    Optional<RefreshTokenEntity> findByToken(String token);

    List<RefreshTokenEntity> findByUser(UserEntity user);

    void deleteAllByUser(UserEntity user);
}
