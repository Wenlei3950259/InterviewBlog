# G·Code — 开发者的求职博客 + AI 助手

> 一个开源、零中间件依赖的求职 ALL-IN-ONE 平台：写技术博客、记录面经、AI 模拟面试、查询公司情报。

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6db33f)
![Vue](https://img.shields.io/badge/Vue-3.5-42b883)
![DeepSeek](https://img.shields.io/badge/AI-DeepSeek-7c3aed)

```
G_Code/
├── backend/      # Spring Boot 3 + Spring Security + JPA + JWT + DeepSeek
└── frontend/     # Vue 3 + Vite + Pinia + Vue Router
```

## ✨ 核心功能

| 模块 | 说明 |
|---|---|
| 📝 **技术博客** | Markdown 文章 CRUD、分类标签、评论点赞、归档 |
| 🎯 **面试记录** | 私密 timeline，记录每次面试的过程 / 题目 / 反馈 / 复盘，自动统计通过率 |
| 📢 **公开面经** | 把任意私密记录一键发布为公开面经，按公司聚合 |
| 🤖 **AI 求职助手** | DeepSeek 驱动的浮动 ChatDock —— 闲聊问答 / 模拟面试 / 技术讲解 / 简历优化 |
| 🏢 **公司情报** | 公司档案 + 面经聚合 + AI 分析（业务亮点 / 风险 / 适合人群） |
| 🔐 **用户体系** | 注册、登录、JWT 鉴权、角色权限、深浅色主题 |

## 🚀 5 秒启动（零配置）

### 后端（端口 8080）

```bash
cd backend
mvn spring-boot:run
```

默认 `dev` profile，使用 **内存 H2** 数据库，自动初始化示例数据，**无需 MySQL / Redis / Docker**。

启动后访问：
- API: <http://localhost:8080/api>
- H2 Console: <http://localhost:8080/api/h2>（JDBC URL: `jdbc:h2:mem:blogdb`）

### 前端（端口 5173）

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173> 即可。

### 试用账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 普通用户 | `user` | `user123` |

## 🤖 AI 功能配置

AI 助手使用 **DeepSeek API**（OpenAI 兼容协议）。

### 方式一：环境变量（推荐）

```bash
# Windows PowerShell
$env:DEEPSEEK_API_KEY = "sk-xxxxxxxxxxxx"
mvn spring-boot:run

# macOS / Linux
export DEEPSEEK_API_KEY=sk-xxxxxxxxxxxx
mvn spring-boot:run
```

### 方式二：直接修改 `application.yml`

```yaml
app:
  ai:
    deepseek:
      api-key: sk-xxxxxxxxxxxx
      model: deepseek-chat
```

> 申请 Key：<https://platform.deepseek.com>

### 支持的 AI 场景

| 场景 | 用途 |
|---|---|
| 💬 CHAT | 通用问答 |
| 🎙 INTERVIEW_MOCK | 模拟面试（AI 当面试官，逐题提问 + 评分）|
| 📖 EXPLAIN | 技术概念结构化讲解 |
| 📝 RESUME | 简历段落 STAR 法则改写 |
| 🏢 COMPANY | 公司情报维度化分析（在公司详情页触发）|

## 🛠 技术栈

**后端**
- Spring Boot 3.2、Spring Security 6、Spring Data JPA、Hibernate
- JWT (JJWT 0.12)
- JDK 11 HttpClient（DeepSeek SSE 流式调用，无新增依赖）
- H2 / MySQL 8

**前端**
- Vue 3.5 `<script setup>`、Vite 5、Pinia、Vue Router 4
- Axios（普通请求）+ fetch ReadableStream（SSE 流式）
- marked（Markdown 渲染）

**架构特点**
- ✅ 无中间件依赖：不需要 Redis / ES / MQ / Docker，内网开发也能跑
- ✅ AI 流式响应：SSE 实时输出，体验丝滑
- ✅ 设计上下文：见 `.impeccable.md`，避免泛 AI 审美

## 🔧 切到 MySQL（可选）

修改 `backend/src/main/resources/application.yml`：

```yaml
spring:
  profiles:
    active: test    # 或 prod
```

然后在 `application-test.yml` / `application-prod.yml` 里填好数据库连接即可。

## 📁 目录结构

```
backend/src/main/java/com/gcode/blog/
├── BlogApplication.java
├── common/        # 统一返回 R<T> / 分页 / 全局异常
├── config/        # 数据初始化
├── controller/    # REST 接口（Post / Interview / Company / ...）
├── ai/            # AI 模块（DeepSeek 客户端 / Chat Service / SSE Controller）
├── company/       # 公司情报增强（Skill 接入点 + Mock 实现）
├── entity/        # JPA 实体
├── repository/    # 数据访问
└── security/      # JWT / SecurityConfig

frontend/src/
├── api/           # axios + SSE 流式封装
├── components/
│   ├── AiDock.vue       # 全局 AI 浮动对话框
│   └── ...
├── stores/        # Pinia stores
├── views/
│   ├── InterviewList.vue   # 面试记录列表 + 统计
│   ├── InterviewEditor.vue # 编辑器
│   ├── InterviewDetail.vue # 详情
│   ├── Companies.vue       # 公司库
│   ├── CompanyDetail.vue   # 公司详情
│   └── ...
└── router/
```

## 🗺 路线图

- [x] **v1.0 MVP** — 博客 / 面试记录 / DeepSeek 问答 / 公司情报（Mock）
- [ ] **v1.1** — 求职看板（拖拽）/ 题目库 / AI 模拟面试评估报告
- [ ] **v1.2** — 接入企查查 Skill / AI 面试复盘 / 简历模板
- [ ] **v1.3** — 数据看板 / 每日一题 / 复习提醒

## 🤝 贡献

欢迎 PR & Issue。本项目坚持：

- **无中间件依赖**：v1.x 不引入 Redis / ES / MQ / Docker
- **零配置启动**：H2 内存库 + 内置示例数据
- **设计有意图**：参考 `.impeccable.md`，避免 AI 套路化 UI

## 📄 License

MIT © G·Code
