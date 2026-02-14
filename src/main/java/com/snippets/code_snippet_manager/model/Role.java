package com.snippets.code_snippet_manager.model;

import com.snippets.code_snippet_manager.model.enums.ERole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roles")
@Data // Lombok: Generates getters, setters, toString, equals, hashCode
@NoArgsConstructor // Lombok: Generates no-argument constructor
@AllArgsConstructor // Lombok: Generates constructor with all fields
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Use Integer for IDs, as we'll have few roles

    @Enumerated(EnumType.STRING) // Store enum name as String in DB
    @Column(length = 20)
    private ERole name; // e.g., "ROLE_USER"
}