package com.snippets.code_snippet_manager.repository;

import com.snippets.code_snippet_manager.model.SnippetVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SnippetVersionRepository extends JpaRepository<SnippetVersion, Long> {
    List<SnippetVersion> findBySnippetIdOrderByCreatedAtDesc(Long snippetId); // Get versions for a snippet, newest first
}