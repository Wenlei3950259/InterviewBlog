package com.gcode.blog.controller;

import com.gcode.blog.common.R;
import com.gcode.blog.entity.Comment;
import com.gcode.blog.entity.Post;
import com.gcode.blog.entity.User;
import com.gcode.blog.repository.CommentRepository;
import com.gcode.blog.repository.PostRepository;
import com.gcode.blog.repository.UserRepository;
import com.gcode.blog.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentController(CommentRepository commentRepository, PostRepository postRepository,
                             UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/post/{postId}")
    public R<List<Map<String, Object>>> listByPost(@PathVariable Long postId) {
        List<Comment> list = commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
        List<Map<String, Object>> data = list.stream().map(c -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", c.getId());
            m.put("content", c.getContent());
            m.put("createdAt", c.getCreatedAt());
            m.put("parentId", c.getParentId());
            if (c.getUser() != null) {
                m.put("author", Map.of(
                        "nickname", c.getUser().getNickname() == null ? c.getUser().getUsername() : c.getUser().getNickname(),
                        "avatar", c.getUser().getAvatar() == null ? "" : c.getUser().getAvatar()));
            } else {
                m.put("author", Map.of(
                        "nickname", c.getGuestName() == null ? "游客" : c.getGuestName(),
                        "avatar", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + (c.getGuestName() == null ? "guest" : c.getGuestName())));
            }
            return m;
        }).collect(Collectors.toList());
        return R.ok(data);
    }

    @PostMapping("/post/{postId}")
    public R<?> create(@PathVariable Long postId, @RequestBody Map<String, Object> body,
                       @AuthenticationPrincipal AuthUser me) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("文章不存在"));
        Comment c = new Comment();
        c.setPost(post);
        c.setContent((String) body.get("content"));
        Object pid = body.get("parentId");
        if (pid != null) c.setParentId(Long.valueOf(pid.toString()));
        if (me != null) {
            User u = userRepository.findById(me.id()).orElse(null);
            c.setUser(u);
        } else {
            c.setGuestName((String) body.getOrDefault("guestName", "游客"));
            c.setGuestEmail((String) body.get("guestEmail"));
        }
        commentRepository.save(c);
        return R.ok();
    }
}
