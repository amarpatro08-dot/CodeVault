package com.snippets.code_snippet_manager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "snippets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Snippet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(columnDefinition = "TEXT", nullable = false) // Use TEXT for potentially long code content
    private String code;
    private String language; // e.g., "java", "javascript", "python", "plaintext"
    @Column(columnDefinition = "TEXT")
    private String description; // Optional
    private boolean isPublic = false; // Default to private

    @ManyToOne(fetch = FetchType.LAZY) // Many snippets can belong to one owner
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @CreationTimestamp // Automatically sets creation timestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp // Automatically updates timestamp on modification
    private LocalDateTime updatedAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_version_id")
    private SnippetVersion currentVersion;

    @OneToMany(mappedBy = "snippet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<SnippetVersion> versions = new ArrayList<>();

    @OneToMany(mappedBy = "snippet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SnippetPermission> permissions = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY) // Many-to-many with Tags
    @JoinTable(name = "snippet_tags", // Junction table
               joinColumns = @JoinColumn(name = "snippet_id"),
               inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

}