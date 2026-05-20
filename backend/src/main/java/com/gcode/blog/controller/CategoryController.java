package com.gcode.blog.controller;

import com.gcode.blog.common.R;
import com.gcode.blog.entity.Category;
import com.gcode.blog.repository.CategoryRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryRepository repo;

    public CategoryController(CategoryRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public R<List<Category>> list() {
        return R.ok(repo.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<Category> create(@RequestBody Category c) {
        return R.ok(repo.save(c));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Category> update(@PathVariable Long id, @RequestBody Category c) {
        c.setId(id);
        return R.ok(repo.save(c));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return R.ok();
    }
}
