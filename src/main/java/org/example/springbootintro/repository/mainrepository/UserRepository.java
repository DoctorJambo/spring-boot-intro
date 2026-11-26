package org.example.springbootintro.repository.mainrepository;

import jakarta.validation.constraints.NotBlank;
import java.util.Optional;
import org.example.springbootintro.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(@NotBlank String email);

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByEmail(String email);
}
