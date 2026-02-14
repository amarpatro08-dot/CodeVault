package com.snippets.code_snippet_manager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users",
       uniqueConstraints = { // Ensures username and email are unique
               @UniqueConstraint(columnNames = "username"),
               @UniqueConstraint(columnNames = "email")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Will be stored hashed (encrypted)

    @Column(nullable = false)
    private String email;

    @ManyToMany(fetch = FetchType.LAZY) // Many-to-Many relationship with roles
    @JoinTable(name = "user_roles", // Junction table for the relationship
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>(); // User can have multiple roles
}