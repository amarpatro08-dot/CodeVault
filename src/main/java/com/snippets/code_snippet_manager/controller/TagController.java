package com.snippets.code_snippet_manager.controller;

import com.snippets.code_snippet_manager.model.Tag;
import com.snippets.code_snippet_manager.payload.response.TagResponse;
import com.snippets.code_snippet_manager.repository.TagRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tags")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TagController {

    private final TagRepository tagRepository;

    public TagController(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAllTags() {
        List<TagResponse> tags = tagRepository.findAll().stream()
                .map(t -> new TagResponse(t.getId(), t.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(tags);
    }
}
