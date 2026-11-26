package org.example.springbootintro.repository.mainrepository;

import org.example.springbootintro.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
