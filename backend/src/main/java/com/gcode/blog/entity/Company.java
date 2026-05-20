package com.gcode.blog.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公司基础档案（本地缓存层）。
 * 详细信息（股东、财报等）通过 Skill 实时拉取，结果存到 extraJson。
 */
@Data
@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /** 别名，逗号分隔，例如 "字节,字节跳动,ByteDance" */
    @Column(length = 200)
    private String aliases;

    @Column(length = 50)
    private String industry;

    /** 规模：1-50 / 51-200 / 201-500 / 501-1000 / 1001-5000 / 5000+ */
    @Column(length = 30)
    private String scale;

    @Column(length = 200)
    private String location;

    /** 用户综合评分平均（1-5） */
    private Double rating = 0.0;

    /** 标签：逗号分隔，外企/国企/996/扁平 等 */
    @Column(length = 200)
    private String tags;

    @Column(length = 500)
    private String logo;

    @Column(length = 1000)
    private String description;

    /** 上次通过 Skill 拉取详细信息的时间 */
    private LocalDateTime lastSyncAt;

    /** Skill 返回的详细信息 JSON（财务/股东/高管...） */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String extraJson;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
