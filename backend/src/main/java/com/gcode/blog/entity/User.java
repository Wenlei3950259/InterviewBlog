package com.gcode.blog.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(length = 100)
    private String nickname;

    @Column(length = 200)
    private String avatar;

    @Column(length = 200)
    private String email;

    @Column(length = 500)
    private String bio;

    @Column(length = 20)
    private String role = "USER"; // USER / ADMIN

    private LocalDateTime createdAt = LocalDateTime.now();
}
