package com.gcode.blog.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 面试记录 —— 用户求职过程中每一次面试的完整复盘。
 * 默认私密（isPublic=false），用户可主动公开转为面经。
 */
@Data
@Entity
@Table(name = "interviews")
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 公司名称（冗余存储，与 Company 表名称松绑） */
    @Column(nullable = false, length = 100)
    private String company;

    /** 岗位，例如 "Java 后端开发" */
    @Column(nullable = false, length = 100)
    private String position;

    /** 级别 / 职级，如 校招 / P5 / 高级工程师 */
    @Column(length = 50)
    private String level;

    /** 第几轮：一面 / 二面 / 三面 / HR面 / 终面 */
    @Column(length = 30)
    private String round;

    /** 面试日期 */
    private LocalDate interviewDate;

    /** 时长（分钟） */
    private Integer duration;

    /** 渠道：内推 / 官网 / 猎头 / 招聘网站 */
    @Column(length = 30)
    private String channel;

    /** 结果：PENDING / PASSED / FAILED / OFFER / WITHDRAW */
    @Column(length = 20)
    private String result = "PENDING";

    /** 难度 1-5 */
    private Integer difficulty;

    /** 心情，emoji 或简短描述 */
    @Column(length = 30)
    private String mood;

    /** 面试官反馈 */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String feedback;

    /** 题目与自答（Markdown 富文本，前端结构化编辑后存为 JSON 字符串） */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String questions;

    /** 个人复盘总结（Markdown） */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String summary;

    /** 是否公开（true 才会展示为公开面经） */
    private Boolean isPublic = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
