package com.snippets.code_snippet_manager.repository;

import com.snippets.code_snippet_manager.model.Snippet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SnippetRepository extends JpaRepository<Snippet, Long>, JpaSpecificationExecutor<Snippet> {
    List<Snippet> findByOwner_Id(Long ownerId);
    List<Snippet> findByIsPublicTrue();
    List<Snippet> findByPermissions_User_Id(Long userId);
}