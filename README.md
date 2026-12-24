# 墨屿 Moyu Notes · 个人博客与内容管理系统

> 把零散的思考，写成一座可以回望的岛。

墨屿是个人项目规划中的第三个作品：一个前后端分离、可打包为单个 JAR 运行的全栈博客系统。它不只支持写文章，还包含一套完整的内容运营后台：访客可以阅读、筛选和搜索文章；登录用户可以写作、管理草稿、评论与维护个人资料；管理员可以管理文章、评论、用户、分类与标签。

技术栈为 **Spring Boot 3 + Spring Security + JWT + Spring Data JPA + MySQL + Vue 3 + Vite**。交付版本已经通过真实 API 集成测试、真实 Chrome 浏览器端到端测试及移动端布局检查。

## 界面预览

| 墨屿首页 | 站内搜索 |
| :---: | :---: |
| ![墨屿首页](docs/screenshots/01-home.png) | ![站内搜索](docs/screenshots/03-search.png) |
| **Markdown 分栏编辑与实时预览** | **后台概览** |
| ![Markdown 编辑器](docs/screenshots/05-editor.png) | ![后台概览](docs/screenshots/06-admin-overview.png) |
| **分类与标签管理** | **手机端首页（390px）** |
| ![分类与标签管理](docs/screenshots/10-admin-taxonomies.png) | <img src="docs/screenshots/11-mobile-home.png" alt="手机端首页" width="220"> |

更多截图位于 [docs/screenshots](docs/screenshots)：包括文章列表、文章详情、后台文章/评论/用户管理与移动端文章、搜索页面。

## 功能清单

| 模块 | 能力 |
| --- | --- |
| 用户与认证 | 注册、登录（用户名或邮箱）、BCrypt 密码加密、JWT 无状态认证、个人资料查看与修改、登录态持久化、退出登录 |
| 文章写作 | 新建、编辑、删除；保存草稿、发布；自动生成摘要与预计阅读时长；封面图 URL、分类与标签、精选文章；长文 `LONGTEXT` 存储 |
| Markdown 编辑 | 工具栏、分栏实时预览、纯编辑/纯预览切换、字数与阅读时长提示；`marked` 解析、`DOMPurify` 净化后渲染 |
| 文章浏览 | 首页精选与最新文章、文章列表分页、按分类/标签/关键词/精选/排序筛选、详情页阅读量累计 |
| 评论互动 | 登录用户发表评论、最新评论优先展示、评论数量统计、作者删除自己的评论、管理员可删除任意评论 |
| 全站搜索 | 同时检索已发布文章的标题/摘要/正文与公开评论，展示命中数量、文章卡片与评论结果 |
| 后台管理 | 概览统计、文章搜索与删除、评论搜索与删除、用户搜索/停用/启用/角色调整、分类与标签的创建/编辑/删除 |
| 内容初始化 | 空库首次启动自动创建管理员、4 个分类、6 个标签与 3 篇示例文章 |
| 响应式界面 | 桌面端与平板自适应；390px 手机端提供汉堡菜单、单列文章卡片、自适应搜索与底部信息区 |

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 前端 | Vue 3（`<script setup>` 组合式 API）、Vue Router 4（Hash 模式）、Vite 8、原生 CSS 设计系统、`marked`、`DOMPurify` |
| 后端 | Java 21、Spring Boot 3.5、Spring MVC、Spring Data JPA / Hibernate、Bean Validation |
| 安全 | Spring Security、JWT（jjwt 0.12）、BCrypt、方法级/路由级角色控制、用户状态实时校验 |
| 数据库 | MySQL 9（兼容 MySQL 8），utf8mb4，InnoDB |
| 构建与部署 | Maven（前端 `dist` 自动打入 Spring Boot 可执行 JAR）、npm |

## 系统架构

```mermaid
flowchart LR
    A["浏览器<br/>Vue 3 SPA（Hash 路由）"] -->|"HTTP /api（JSON）"| B["Spring Security<br/>JWT 认证过滤器"]
    B --> C["Controller 层"]
    C --> D["Service 层 / 事务"]
    D --> E["Spring Data JPA"]
    E --> F[("MySQL · blog_cms")]
    G["frontend/dist"] -->|"Maven 资源打包"| H["Spring Boot 可执行 JAR"]
    H -. "同源托管静态页面" .-> A
```

- 开发时前端由 Vite（端口 `5173`）托管，并将 `/api` 代理到后端 `http://127.0.0.1:8080`。
- 交付时前端构建为静态资源，由 Maven 复制进 JAR 的 `static/`；启动一个进程即可访问完整站点。
- 前后端通过 REST JSON 交互；认证使用 `Authorization: Bearer <token>`，无服务端 Session。

### 目录结构

```text
personal-blog/
├─ backend/
│  ├─ pom.xml
│  └─ src/main/
│     ├─ java/com/moyu/blog/
│     │  ├─ config/        # 安全、JPA 审计、数据初始化、异常与 Web 配置
│     │  ├─ controller/    # Auth / Article / Comment / Content / Admin
│     │  ├─ domain/        # User、Article、Category、Tag、Comment 及枚举
│     │  ├─ dto/           # 请求、响应、后台管理 DTO
│     │  ├─ exception/     # 统一业务异常与全局异常处理
│     │  ├─ repository/    # Spring Data JPA 仓库
│     │  ├─ security/      # JWT、过滤器、UserDetailsService
│     │  ├─ service/       # 业务逻辑与权限边界
│     │  └─ util/          # Slug 等工具
│     └─ resources/application.yml
├─ frontend/
│  ├─ src/
│  │  ├─ api/              # fetch 封装、认证与业务接口
│  │  ├─ components/       # Header、Footer、Toast、文章卡片等
│  │  ├─ router/           # 页面路由与登录/管理员守卫
│  │  ├─ stores/           # 认证状态
│  │  ├─ utils/            # Markdown 解析、净化与展示工具
│  │  ├─ views/            # 首页、列表、详情、编辑器、后台等页面
│  │  └─ styles.css        # 完整视觉与响应式样式
│  ├─ package.json
│  └─ vite.config.js
├─ docs/screenshots/       # 桌面端与移动端验收截图
└─ README.md
```

## 快速开始

### 1. 环境要求

- JDK 21 或更高版本（本次使用 JDK 24 构建与运行）
- Maven 3.9+
- Node.js 22+（本次使用 Node 24.18）
- MySQL 8.0+（本次使用 MySQL 9.4）

### 2. 准备数据库

在 MySQL 中创建数据库与最小权限应用账号（示例密码请替换为自己的强密码）：

```sql
CREATE DATABASE IF NOT EXISTS blog_cms
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'blog_app'@'localhost' IDENTIFIED BY 'replace-with-a-strong-password';
CREATE USER IF NOT EXISTS 'blog_app'@'127.0.0.1' IDENTIFIED BY 'replace-with-a-strong-password';
GRANT ALL PRIVILEGES ON blog_cms.* TO 'blog_app'@'localhost';
GRANT ALL PRIVILEGES ON blog_cms.* TO 'blog_app'@'127.0.0.1';
FLUSH PRIVILEGES;
```

不需要手工建表：首次启动时 Hibernate 会根据实体建表（`ddl-auto: update`），`DataInitializer` 随后写入管理员与示例内容。

### 3. 配置

仓库里的 `application.yml` 不包含数据库密码、JWT 密钥或管理员密码等敏感默认值。本地开发建议复制示例文件并填写自己的值：

```powershell
Copy-Item backend\src\main\resources\application-local.example.yml backend\src\main\resources\application-local.yml
```

`application-local.yml` 已被 `.gitignore` 和 `.dockerignore` 忽略，不会被提交或打进镜像。启动前设置 `SPRING_PROFILES_ACTIVE=local`（或直接使用下表的环境变量）：

| 环境变量 | 用途 | 默认值/说明 |
| --- | --- | --- |
| `SERVER_PORT` | 后端端口 | `8080` |
| `BLOG_DB_URL` | JDBC 连接串 | `jdbc:mysql://127.0.0.1:3306/blog_cms?...` |
| `BLOG_DB_USERNAME` | 数据库账号 | `blog_app` |
| `BLOG_DB_PASSWORD` | 数据库密码 | **必填**，本地配置或环境变量提供 |
| `BLOG_JWT_SECRET` | JWT 签名密钥 | **必填**，建议使用至少 32 字节的强随机值 |
| `BLOG_ADMIN_USERNAME` | 初始管理员用户名 | `admin` |
| `BLOG_ADMIN_EMAIL` | 初始管理员邮箱 | `admin@moyu.local` |
| `BLOG_ADMIN_PASSWORD` | 初始管理员密码 | **必填**，只在首次创建管理员时生效 |

> 安全提示：不要把真实的 `.env`、`application-local.yml`、数据库密码、JWT 密钥或管理员密码提交到 Git。部署到公网时请使用全新的强随机管理员密码和 JWT 密钥。

### 4. 开发模式

启动后端（终端一）：

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "local"
mvn spring-boot:run
```

启动前端（终端二）：

```powershell
cd frontend
npm install
npm run dev
```

打开 `http://localhost:5173`。Vite 会把 `/api` 代理到 `http://127.0.0.1:8080`。

### 5. 单 JAR 交付模式

先构建前端，再让 Maven 把 `frontend/dist` 打入 JAR：

```powershell
cd frontend
npm install
npm run build

cd ../backend
$env:SPRING_PROFILES_ACTIVE = "local"
mvn clean package
java -jar target/personal-blog-backend-1.0.0.jar
```

打开 `http://localhost:8080` 即可使用完整系统；无需另外启动 Node 服务。

首次启动会初始化管理员账号（用户名与密码来自 `BLOG_ADMIN_USERNAME` / `BLOG_ADMIN_PASSWORD` 或本地配置）以及 3 篇已发布示例文章、4 个分类、6 个标签。示例内容只在对应表为空时写入，不会覆盖已有文章。

### 6. 生产环境与容器

仓库根目录提供多阶段 `Dockerfile`：构建 Vue 前端，将静态资源打入 Spring Boot JAR，再以非 root 用户运行。生产配置 `application-prod.yml` 强制从环境变量读取数据库连接、JWT 密钥和管理员密码：

```powershell
docker build -t moyu-blog .
docker run -d --name moyu-blog -p 8080:8080 `
  -e BLOG_DB_URL="jdbc:mysql://<数据库主机>:3306/<数据库>?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC" `
  -e BLOG_DB_USERNAME="<数据库用户>" `
  -e BLOG_DB_PASSWORD="<数据库密码>" `
  -e BLOG_JWT_SECRET="<强随机JWT密钥>" `
  -e BLOG_ADMIN_PASSWORD="<强随机管理员密码>" `
  moyu-blog
```

托管平台部署时，将上述数据库配置和密钥设置为平台环境变量，并把启动服务暴露的端口设为 `8080`。首次启动由 Hibernate 在空库中建表；数据持久化依赖外部 MySQL，不要把数据库当作容器临时文件。

## 数据库设计

```mermaid
erDiagram
    USERS ||--o{ ARTICLES : "撰写"
    USERS ||--o{ COMMENTS : "发表"
    CATEGORIES ||--o{ ARTICLES : "分类"
    ARTICLES ||--o{ COMMENTS : "拥有"
    ARTICLES ||--o{ ARTICLE_TAGS : "关联"
    TAGS ||--o{ ARTICLE_TAGS : "关联"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar display_name
        varchar role
        boolean enabled
    }
    ARTICLES {
        bigint id PK
        varchar title
        varchar slug UK
        longtext content
        varchar status
        boolean featured
        bigint view_count
        int reading_time
        datetime published_at
    }
    COMMENTS {
        bigint id PK
        longtext content
        bigint article_id FK
        bigint user_id FK
    }
    CATEGORIES {
        bigint id PK
        varchar name UK
        varchar slug UK
        varchar color
    }
    TAGS {
        bigint id PK
        varchar name UK
        varchar slug UK
    }
    ARTICLE_TAGS {
        bigint article_id FK
        bigint tag_id FK
    }
```

| 表 | 说明 |
| --- | --- |
| `users` | 用户、角色（`USER` / `ADMIN`）、启用状态、昵称与简介；`username`、`email` 唯一 |
| `articles` | 标题、唯一 slug、摘要、Markdown 正文（`LONGTEXT`）、封面、状态（`DRAFT` / `PUBLISHED`）、是否精选、阅读量、预计阅读时长、作者、分类、发布时间 |
| `categories` | 分类名称、唯一 slug、描述、主题色 |
| `tags` | 标签名称、唯一 slug |
| `article_tags` | 文章与标签多对多关联表 |
| `comments` | 评论正文、所属文章、评论用户、创建时间 |

设计要点：

- 草稿只有作者本人与管理员可见、可编辑；他人访问返回 404，不泄露是否存在。
- 删除文章会级联清理该文章的评论和标签关联；仍被文章引用的分类/标签不允许删除，避免破坏内容归类。
- 用户被停用后，已有 JWT 立即失效；角色调整也会在后续请求中生效。
- 文章发布时间在首次发布时写入；文章发布后可被搜索与分类标签筛选。

## API 一览

基础地址：`http://localhost:8080`。除公开接口外，请在请求头携带 `Authorization: Bearer <token>`。

### 认证与账号

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 注册普通用户 | 公开 |
| POST | `/api/auth/login` | 使用用户名或邮箱 + 密码登录，返回 JWT 与用户信息 | 公开 |
| GET | `/api/auth/me` | 当前登录用户资料 | 登录 |
| PUT | `/api/auth/me` | 修改昵称、简介等个人资料 | 登录 |

### 文章、评论、分类标签与搜索

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/articles` | 分页查询已发布文章，支持关键词、分类、标签、精选与排序 | 公开 |
| GET | `/api/articles/{slug}` | 已发布文章详情；草稿仅作者/管理员可预览 | 公开/作者或管理员 |
| GET | `/api/me/articles` | 当前用户自己的文章（含草稿） | 登录 |
| POST | `/api/articles` | 新建文章，默认保存为草稿 | 登录 |
| PUT | `/api/articles/{id}` | 编辑或发布自己的文章 | 作者/管理员 |
| DELETE | `/api/articles/{id}` | 删除文章 | 作者/管理员 |
| GET | `/api/articles/{slug}/comments` | 获取文章评论（草稿评论区沿用草稿可见性） | 公开/作者或管理员 |
| POST | `/api/articles/{slug}/comments` | 对已发布文章发表评论 | 登录 |
| DELETE | `/api/comments/{id}` | 删除评论 | 评论作者/管理员 |
| GET | `/api/categories` | 分类列表 | 公开 |
| GET | `/api/tags` | 标签列表 | 公开 |
| GET | `/api/search` | 全站搜索：同时返回已发布文章命中与公开评论命中 | 公开 |

### 管理后台

所有路径以 `/api/admin` 开头，均要求 `ADMIN` 角色。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/overview` | 平台概览统计（文章、评论、用户、阅读量、最近内容） |
| GET | `/users` | 用户搜索/筛选 |
| PATCH | `/users/{id}` | 调整用户角色、启用/停用状态（不能停用自己） |
| GET | `/articles` | 文章搜索与管理列表（含评论数） |
| GET | `/comments` | 评论搜索列表 |
| DELETE | `/comments/{id}` | 删除任意评论 |
| GET / POST | `/categories` | 查询 / 新建分类 |
| PUT / DELETE | `/categories/{id}` | 编辑 / 删除分类 |
| GET / POST | `/tags` | 查询 / 新建标签 |
| PUT / DELETE | `/tags/{id}` | 编辑 / 删除标签 |

错误统一返回 JSON，例如校验失败 `400`、未登录 `401`、权限不足 `403`、资源不存在或无权查看 `404`、唯一约束冲突 `409`。

## 关键实现说明

- **JWT 与用户状态**：过滤器解析 Token 后重新加载用户；用户不存在、被停用或角色已变更时，不会沿用 Token 中的旧权限。
- **内容安全**：密码只保存 BCrypt 摘要；Markdown 渲染先经 `marked` 再经 `DOMPurify`，避免文章预览/正文注入脚本。
- **文章读写模型**：公开列表只查询 `PUBLISHED`；作者与管理员读取草稿时走同一可见性规则，评论区也遵循该规则。
- **搜索**：在文章标题、摘要、正文及评论正文中做关键词匹配，且只返回公开内容；结果分为文章与评论两部分。
- **前端体验**：统一 API 错误提示、加载骨架、操作 Toast、提交防重复、路由级登录/管理员守卫、首页内容与表单校验。
- **打包一致性**：Maven 在 `process-resources` 阶段拷贝 `frontend/dist`，因此运行 JAR 时静态页面与 API 同源，无需处理跨域或单独部署前端。

## 验证与质量

项目在交付前使用真实后端、真实 MySQL 与真实 Chrome 完成了以下验收：

| 检查 | 结果 |
| --- | --- |
| 前端生产构建 `npm run build` | 通过，Vite 8 生成完整按路由拆分的资源 |
| 后端构建 `mvn -DskipTests package` | 通过，生成可执行 JAR |
| API 集成回归 | **66 项全部通过**：认证与资料、文章/草稿/发布、评论权限、搜索、后台统计与内容治理、用户停用后旧令牌失效、分类标签引用保护等 |
| Playwright 真实浏览器 E2E | **17 个流程步骤全部通过**：注册登录、资料修改、Markdown 编辑与预览、保存草稿、发布、评论、全站搜索联动、后台概览/文章/评论/用户/分类标签管理、安全退出与 390px 移动端 |
| 移动端专项检查 | 390px 下首页、文章列表、搜索、登录、注册 5 个页面无横向溢出，菜单按钮可见，无控制台错误或异常 HTTP 响应；首页菜单可正常打开并跳转 |

验收过程中产生的用户、文章、评论、分类与标签测试数据已清理，数据库恢复为 1 个管理员、3 篇示例文章、4 个分类、6 个标签的初始状态。截图保存在 `docs/screenshots/`，不是设计稿，而是由真实浏览器渲染后截取。

## 已知边界与后续可扩展方向

- 当前封面仅支持填写图片 URL，未实现图片上传与对象存储；可扩展本地/OSS 媒体库。
- 评论为单层留言，不支持回复、点赞、敏感词审核；可扩展多级评论与审核队列。
- 注册不包含邮箱验证、找回密码；JWT 为 7 天有效期且无刷新令牌轮换，适合个人项目演示。
- 当前使用 `ddl-auto: update` 与自动初始化数据，方便本地快速开始；生产部署建议替换为 Flyway/Liquibase 迁移、关闭默认账号/演示数据，并引入 Redis 验证码、限流或独立搜索服务等。
- 搜索基于数据库模糊匹配，数据规模增大后可替换为 MySQL FULLTEXT 或 Elasticsearch。

## 项目系列

| 阶段 | 项目 | 主要技术 |
| --- | --- | --- |
| 第一阶段 | 校园二手交易平台（`campus-market`） | Python · Flask · MySQL · Web 全栈基础 |
| 第二阶段 | AI 智能学习助手（`ai-study-assistant`） | Python · Flask · 文档解析 · AI 应用 |
| 第三阶段 | 墨屿个人博客与内容管理系统（`personal-blog`，本项目） | Java · Spring Boot · Vue 3 · MySQL |

---

如果这座小岛对你的学习或项目实践有一点帮助，欢迎从写下第一篇文章开始。
