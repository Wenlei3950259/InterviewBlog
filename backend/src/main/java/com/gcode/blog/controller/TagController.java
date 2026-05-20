package com.gcode.blog.controller;

import com.gcode.blog.common.R;
import com.gcode.blog.entity.Tag;
import com.gcode.blog.repository.TagRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
public class TagController {

    private final TagRepository repo;

    public TagController(TagRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public R<List<Tag>> list() {
        return R.ok(repo.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<Tag> create(@RequestBody Tag t) {
        return R.ok(repo.save(t));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return R.ok();
    }
}
