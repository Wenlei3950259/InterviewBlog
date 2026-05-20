package com.gcode.blog.controller;

import com.gcode.blog.common.PageResult;
import com.gcode.blog.common.R;
import com.gcode.blog.entity.Category;
import com.gcode.blog.entity.Post;
import com.gcode.blog.entity.Tag;
import com.gcode.blog.entity.User;
import com.gcode.blog.repository.CategoryRepository;
import com.gcode.blog.repository.PostRepository;
import com.gcode.blog.repository.TagRepository;
import com.gcode.blog.repository.UserRepository;
import com.gcode.blog.security.AuthUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public PostController(PostRepository postRepository, CategoryRepository categoryRepository,
                          TagRepository tagRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public R<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId) {
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), size,
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> result = (tagId != null)
                ? postRepository.findByTagId(tagId, pr)
                : postRepository.search(keyword, categoryId, pr);
        List<Map<String, Object>> records = result.getContent().stream()
                .map(this::toBrief).collect(Collectors.toList());
        return R.ok(new PageResult<>(records, result.getTotalElements(), page, size));
    }

    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("文章不存在"));
        p.setViews(p.getViews() + 1);
        postRepository.save(p);
        return R.ok(toFull(p));
    }

    @PostMapping("/{id}/like")
    public R<?> like(@PathVariable Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("文章不存在"));
        p.setLikes(p.getLikes() + 1);
        postRepository.save(p);
        return R.ok(p.getLikes());
    }

    @GetMapping("/hot")
    public R<List<Map<String, Object>>> hot() {
        List<Post> list = postRepository.findAll(Sort.by(Sort.Direction.DESC, "views"));
        return R.ok(list.stream().limit(5).map(this::toBrief).collect(Collectors.toList()));
    }

    @GetMapping("/archive")
    public R<List<Map<String, Object>>> archive() {
        List<Post> list = postRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return R.ok(list.stream().map(this::toBrief).collect(Collectors.toList()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> create(@RequestBody Map<String, Object> body, @AuthenticationPrincipal AuthUser me) {
        Post p = new Post();
        applyBody(p, body);
        User author = userRepository.findById(me.id()).orElseThrow();
        p.setAuthor(author);
        postRepository.save(p);
        return R.ok(p.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Post p = postRepository.findById(id).orElseThrow();
        applyBody(p, body);
        p.setUpdatedAt(LocalDateTime.now());
        postRepository.save(p);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> delete(@PathVariable Long id) {
        postRepository.deleteById(id);
        return R.ok();
    }

    @SuppressWarnings("unchecked")
    private void applyBody(Post p, Map<String, Object> body) {
        p.setTitle((String) body.get("title"));
        p.setSummary((String) body.get("summary"));
        p.setContent((String) body.get("content"));
        p.setCoverImage((String) body.get("coverImage"));
        p.setStatus((String) body.getOrDefault("status", "PUBLISHED"));
        Object cid = body.get("categoryId");
        if (cid != null) {
            Category c = categoryRepository.findById(Long.valueOf(cid.toString())).orElse(null);
            p.setCategory(c);
        }
        List<Object> tagIds = (List<Object>) body.get("tagIds");
        if (tagIds != null) {
            Set<Tag> tags = new HashSet<>();
            for (Object tid : tagIds) {
                tagRepository.findById(Long.valueOf(tid.toString())).ifPresent(tags::add);
            }
            p.setTags(tags);
        }
    }

    private Map<String, Object> toBrief(Post p) {
        return Map.of(
                "id", p.getId(),
                "title", p.getTitle(),
                "summary", p.getSummary() == null ? "" : p.getSummary(),
                "coverImage", p.getCoverImage() == null ? "" : p.getCoverImage(),
                "views", p.getViews(),
                "likes", p.getLikes(),
                "createdAt", p.getCreatedAt(),
                "category", p.getCategory() == null ? null : Map.of("id", p.getCategory().getId(), "name", p.getCategory().getName()),
                "tags", p.getTags().stream().map(t -> Map.of("id", t.getId(), "name", t.getName(), "color", t.getColor() == null ? "" : t.getColor())).collect(Collectors.toList()),
                "author", p.getAuthor() == null ? null : Map.of(
                        "id", p.getAuthor().getId(),
                        "nickname", p.getAuthor().getNickname() == null ? p.getAuthor().getUsername() : p.getAuthor().getNickname(),
                        "avatar", p.getAuthor().getAvatar() == null ? "" : p.getAuthor().getAvatar())
        );
    }

    private Map<String, Object> toFull(Post p) {
        Map<String, Object> brief = new java.util.HashMap<>(toBrief(p));
        brief.put("content", p.getContent());
        brief.put("updatedAt", p.getUpdatedAt());
        return brief;
    }
}
