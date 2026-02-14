package com.snippets.code_snippet_manager.repository;

import com.snippets.code_snippet_manager.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByName(String name); // Find a tag by its name
    List<Tag> findByNameIn(Set<String> names); // Find multiple tags by their names
}