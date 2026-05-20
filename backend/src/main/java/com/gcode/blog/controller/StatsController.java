package com.gcode.blog.controller;

import com.gcode.blog.common.R;
import com.gcode.blog.repository.CategoryRepository;
import com.gcode.blog.repository.CommentRepository;
import com.gcode.blog.repository.PostRepository;
import com.gcode.blog.repository.TagRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatsController {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CommentRepository commentRepository;

    public StatsController(PostRepository postRepository, CategoryRepository categoryRepository,
                           TagRepository tagRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.commentRepository = commentRepository;
    }

    @GetMapping
    public R<Map<String, Object>> stats() {
        long totalViews = postRepository.findAll().stream().mapToLong(p -> p.getViews() == null ? 0 : p.getViews()).sum();
        return R.ok(Map.of(
                "posts", postRepository.count(),
                "categories", categoryRepository.count(),
                "tags", tagRepository.count(),
                "comments", commentRepository.count(),
                "views", totalViews
        ));
    }
}
