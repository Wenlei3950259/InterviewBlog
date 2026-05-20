package com.gcode.blog.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 对话会话（一个用户可以有多个会话）
 */
@Data
@Entity
@Table(name = "ai_conversations")
public class AiConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 会话标题，前 20 字自动生成或用户重命名 */
    @Column(length = 100)
    private String title;

    /** 场景：CHAT / INTERVIEW_MOCK / RESUME / EXPLAIN / COMPANY */
    @Column(length = 30)
    private String scene = "CHAT";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
