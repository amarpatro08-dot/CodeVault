package com.snippets.code_snippet_manager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tags")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String name; // e.g., "Java", "React", "Algorithm"

    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY) // Mapped by 'tags' field in Snippet entity
    private Set<Snippet> snippets = new HashSet<>();
}