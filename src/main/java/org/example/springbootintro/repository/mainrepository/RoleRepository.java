package org.example.springbootintro.repository.mainrepository;

import java.util.Optional;
import org.example.springbootintro.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(Role.RoleName name);
}
