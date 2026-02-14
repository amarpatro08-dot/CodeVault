package com.snippets.code_snippet_manager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "snippet_versions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SnippetVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // Many versions belong to one snippet
    @JoinColumn(name = "snippet_id", nullable = false)
    private Snippet snippet;

    @Column(name = "code_content", columnDefinition = "TEXT", nullable = false)
    private String code;

    @Column(length = 20)
    private String language; // e.g., "java", "javascript", "python"

    private Integer versionNumber;

    @Column(columnDefinition = "TEXT")
    private String commitMessage;

    @CreationTimestamp
    private LocalDateTime createdAt;
}