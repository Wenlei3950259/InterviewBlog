package com.gcode.blog.config;

import com.gcode.blog.entity.*;
import com.gcode.blog.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 通用的数据初始化器：在数据库为空时插入示例数据。
 * 适用于 H2 / MySQL 等任何数据库。
 */
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           TagRepository tagRepository,
                           PostRepository postRepository,
                           CommentRepository commentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedAll();
        } else {
            // 用户已存在：仍然修正初始密码以保证可登录
            resetPassword("admin", "admin123");
            resetPassword("user", "user123");
        }
    }

    private void seedAll() {
        // ===== Users =====
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setNickname("站长");
        admin.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=admin");
        admin.setEmail("admin@gcode.dev");
        admin.setBio("热爱编程，分享技术。");
        admin.setRole("ADMIN");
        admin.setCreatedAt(LocalDateTime.now());
        userRepository.save(admin);

        User user = new User();
        user.setUsername("user");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setNickname("小明");
        user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=user");
        user.setEmail("user@gcode.dev");
        user.setBio("一名前端开发者");
        user.setRole("USER");
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);

        // ===== Categories =====
        Category c1 = saveCategory("前端开发", "关于 Vue / React / 浏览器的一切", "🎨");
        Category c2 = saveCategory("后端开发", "Java / Spring / 数据库 / 架构", "⚙️");
        Category c3 = saveCategory("人工智能", "LLM, Agent, MCP 等前沿话题", "🤖");
        Category c4 = saveCategory("生活随笔", "记录生活的点滴", "📔");

        // ===== Tags =====
        Tag tVue = saveTag("Vue3", "#42b883");
        Tag tSpring = saveTag("SpringBoot", "#6db33f");
        Tag tTs = saveTag("TypeScript", "#3178c6");
        Tag tAi = saveTag("AI", "#ff6b6b");
        Tag tDocker = saveTag("Docker", "#2496ed");
        Tag tJs = saveTag("JavaScript", "#f7df1e");
        Tag tArch = saveTag("架构", "#8e44ad");
        Tag tLife = saveTag("生活", "#ec4899");

        // ===== Posts =====
        Post p1 = savePost(admin, c1, set(tVue, tJs),
                "为什么 Vue 3 的 Composition API 改变了我的开发方式",
                "从 Options API 到 Composition API，这不仅仅是写法变化，更是组织代码的全新思路。",
                "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=1200",
                """
                # 为什么 Vue 3 的 Composition API 改变了我的开发方式

                Vue 3 推出了 Composition API，它带来的不仅是语法的变化，而是**组织代码思路的改变**。

                ## 一、问题：Options API 的痛点

                在大型项目中，Options API 把同一个逻辑拆散到 `data`、`computed`、`methods`、`watch` 中。

                ## 二、Composition API 的价值

                ```ts
                import { ref, computed } from "vue"

                export function useCounter() {
                  const count = ref(0)
                  const double = computed(() => count.value * 2)
                  function inc() { count.value++ }
                  return { count, double, inc }
                }
                ```

                **逻辑可以以「功能」为单位组合在一起**，可复用、可测试。

                ## 三、与 TypeScript 的天然亲和

                `<script setup lang="ts">` 让类型推断变得无比顺滑。

                ## 总结

                如果你还没用过 Composition API，强烈建议尝试一下，你会回不去。
                """, 1280, 86);

        Post p2 = savePost(admin, c2, set(tSpring, tArch),
                "Spring Boot 3 + JWT 打造现代化无状态鉴权",
                "彻底告别 Session，用一篇文章理清 JWT 的鉴权全流程。",
                "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=1200",
                """
                # Spring Boot 3 + JWT 打造现代化无状态鉴权

                ## 一、为什么选 JWT
                - **无状态**：服务端不存 Session
                - **跨域友好**：天然适合前后端分离
                - **可携带信息**：用户 id / 角色都能编码进去

                ## 二、核心流程
                1. 用户登录 -> 服务端校验后下发 token
                2. 客户端在后续请求中带上 `Authorization: Bearer <token>`
                3. 服务端通过 Filter 解析 token，写入 SecurityContext

                ## 三、注意点
                - secret 必须长度足够（HS256 至少 32 字节）
                - token 一旦签发不可吊销，注意配合短过期时间 + refresh token
                """, 980, 64);

        Post p3 = savePost(admin, c3, set(tAi, tArch),
                "我用 LLM Agent 重构了我的工作流",
                "AI 不再只是聊天工具，它正在成为你日常工作的副驾驶。",
                "https://images.unsplash.com/photo-1620712943543-bcc4688e7485?w=1200",
                """
                # 我用 LLM Agent 重构了我的工作流

                过去一年，AI Agent 的能力发生了**质变**。

                ## 一、能做什么
                - 读代码、改代码、跑测试
                - 查文档、写文档、做总结
                - 自动化重复性运维任务

                ## 二、关键能力：工具调用
                Agent 的核心不是"聪明"，而是能**调用工具**：读文件、执行命令、访问 API。

                ## 三、我的实践
                1. 每天早上抓取 RSS，给我做技术摘要
                2. 自动审查 PR，写 Code Review 评论
                3. 部署失败时自动定位日志中的报错
                """, 2150, 158);

        Post p4 = savePost(admin, c1, set(tTs, tJs),
                "TypeScript 高级类型实战：让你的代码会自己说话",
                "泛型、条件类型、模板字面量，这些「魔法」其实有规律可循。",
                "https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=1200",
                """
                # TypeScript 高级类型实战

                ## 条件类型
                ```ts
                type IsString<T> = T extends string ? true : false
                ```

                ## 映射类型
                ```ts
                type Readonly<T> = { readonly [K in keyof T]: T[K] }
                ```

                ## 模板字面量类型
                ```ts
                type EventName<T extends string> = `on${Capitalize<T>}`
                type Click = EventName<"click"> // "onClick"
                ```
                """, 870, 52);

        Post p5 = savePost(admin, c2, set(tDocker, tArch),
                "Docker 最佳实践：从 800MB 到 80MB 的镜像优化之路",
                "一次真实的镜像瘦身经历，包含具体命令和坑点。",
                "https://images.unsplash.com/photo-1605745341112-85968b19335b?w=1200",
                """
                # Docker 最佳实践：镜像优化

                ## 第一步：选择合适的基础镜像
                `alpine` 系列通常只有几 MB。

                ## 第二步：多阶段构建
                ```dockerfile
                FROM maven:3.9 AS build
                COPY . .
                RUN mvn package -DskipTests

                FROM eclipse-temurin:17-jre-alpine
                COPY --from=build /app/target/*.jar /app.jar
                ENTRYPOINT ["java","-jar","/app.jar"]
                ```

                ## 第三步：清理缓存
                每个 RUN 内的 apt cache 都要立即清理。

                ## 结果
                我的服务镜像从 **800MB -> 80MB**，部署速度快了 5 倍。
                """, 1450, 102);

        Post p6 = savePost(user, c4, set(tLife),
                "关于程序员焦虑的一些碎碎念",
                "在这个变化飞快的行业，如何与焦虑共处。",
                "https://images.unsplash.com/photo-1499750310107-5fef28a66643?w=1200",
                """
                # 关于程序员焦虑的一些碎碎念

                35 岁、AI 替代、裁员……每一个词都让人喘不过气。

                ## 我的几个想法
                1. **关注可迁移能力**：解决问题、沟通、学习能力，比某个具体框架更值钱
                2. **保持身体健康**：写代码是长期战，身体是 1，其它都是 0
                3. **建立自己的输出**：博客、开源项目、个人作品，让世界看见你

                ## 一句话
                **慢慢来，比较快**。
                """, 620, 89);

        // ===== Comments =====
        addComment(p1, user, null, "写得太好了，已收藏！");
        addComment(p1, null, "路人甲", "Composition API 配合 TS 是真的香");
        addComment(p2, user, null, "请问 token 续签的实现方式有哪些？");
        addComment(p3, null, "匿名", "关于 Agent 这块儿，期待更多实战例子");
        addComment(p6, user, null, "焦虑+1，但还是要继续走下去");
    }

    private Category saveCategory(String name, String desc, String icon) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(desc);
        c.setIcon(icon);
        return categoryRepository.save(c);
    }

    private Tag saveTag(String name, String color) {
        Tag t = new Tag();
        t.setName(name);
        t.setColor(color);
        return tagRepository.save(t);
    }

    private Set<Tag> set(Tag... tags) {
        return new LinkedHashSet<>(List.of(tags));
    }

    private Post savePost(User author, Category cat, Set<Tag> tags,
                          String title, String summary, String cover, String content,
                          long views, long likes) {
        Post p = new Post();
        p.setTitle(title);
        p.setSummary(summary);
        p.setCoverImage(cover);
        p.setContent(content);
        p.setViews(views);
        p.setLikes(likes);
        p.setStatus("PUBLISHED");
        p.setCreatedAt(LocalDateTime.now());
        p.setUpdatedAt(LocalDateTime.now());
        p.setAuthor(author);
        p.setCategory(cat);
        p.setTags(new HashSet<>(tags));
        return postRepository.save(p);
    }

    private void addComment(Post post, User u, String guestName, String content) {
        Comment c = new Comment();
        c.setContent(content);
        c.setPost(post);
        c.setUser(u);
        c.setGuestName(guestName);
        c.setCreatedAt(LocalDateTime.now());
        commentRepository.save(c);
    }

    private void resetPassword(String username, String rawPassword) {
        userRepository.findByUsername(username).ifPresent(u -> {
            if (!passwordEncoder.matches(rawPassword, u.getPassword())) {
                u.setPassword(passwordEncoder.encode(rawPassword));
                userRepository.save(u);
            }
        });
    }
}
