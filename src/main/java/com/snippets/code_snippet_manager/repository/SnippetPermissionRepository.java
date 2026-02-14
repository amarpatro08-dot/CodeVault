package com.snippets.code_snippet_manager.repository;

import com.snippets.code_snippet_manager.model.SnippetPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SnippetPermissionRepository extends JpaRepository<SnippetPermission, Long> {
    List<SnippetPermission> findBySnippetId(Long snippetId);
    Optional<SnippetPermission> findBySnippetIdAndUserId(Long snippetId, Long userId);
    boolean existsBySnippetIdAndUserId(Long snippetId, Long userId);
    void deleteBySnippetIdAndUserId(Long snippetId, Long userId);
}
