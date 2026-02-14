package com.snippets.code_snippet_manager.repository;

import com.snippets.code_snippet_manager.model.Role;
import com.snippets.code_snippet_manager.model.enums.ERole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(ERole name); // Custom method to find a role by its enum name
}