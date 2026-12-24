package com.moyu.blog.config;

import com.moyu.blog.domain.Article;
import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Category;
import com.moyu.blog.domain.Role;
import com.moyu.blog.domain.Tag;
import com.moyu.blog.domain.User;
import com.moyu.blog.dto.ArticleDtos.ArticleRequest;
import com.moyu.blog.repository.ArticleRepository;
import com.moyu.blog.repository.CategoryRepository;
import com.moyu.blog.repository.TagRepository;
import com.moyu.blog.repository.UserRepository;
import com.moyu.blog.service.ArticleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ArticleRepository articleRepository;
    private final ArticleService articleService;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           TagRepository tagRepository, ArticleRepository articleRepository,
                           ArticleService articleService, PasswordEncoder passwordEncoder,
                           @Value("${blog.seed.admin-username}") String adminUsername,
                           @Value("${blog.seed.admin-email}") String adminEmail,
                           @Value("${blog.seed.admin-password}") String adminPassword) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.articleRepository = articleRepository;
        this.articleService = articleService;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User admin = userRepository.findByUsernameIgnoreCase(adminUsername).orElseGet(this::createAdmin);
        Category backend = ensureCategory("后端开发", "backend", "Java、Spring 与数据库的工程实践", "#4f7cff");
        Category frontend = ensureCategory("前端手记", "frontend", "界面、交互与前端工程化", "#18a999");
        Category notes = ensureCategory("学习复盘", "notes", "把学过的东西讲清楚", "#e59a3a");
        Category life = ensureCategory("生活随笔", "life", "记录日常的微光", "#d96b8a");
        ensureTag("Java");
        ensureTag("Spring Boot");
        ensureTag("Vue 3");
        ensureTag("MySQL");
        ensureTag("学习方法");
        ensureTag("随笔");

        if (articleRepository.count() == 0) {
            Set<String> tags1 = new LinkedHashSet<>(List.of("随笔", "学习方法"));
            articleService.create(new ArticleRequest(
                    "你好，墨屿：把想法写下来",
                    """
                    # 把想法写下来

                    欢迎来到 **墨屿**，这是一座属于你自己的文字小岛。

                    > 写作不是把脑子里的答案抄下来，而是在书写的过程中，把模糊的念头慢慢照亮。

                    ## 这里可以做什么

                    - 用 **Markdown** 记录学习笔记与生活片段
                    - 通过**分类**与**标签**整理你的知识地图
                    - 在文章下方留下评论，和未来的自己对话
                    - 在后台管理文章、分类、标签与读者

                    ## 一个小建议

                    不必等到“准备好”才开始。先写下一句话，再写下一段，剩下的交给时间。

                    ```java
                    System.out.println("Hello, Moyu!");
                    ```

                    愿你在每一次记录里，都更靠近自己想成为的样子。
                    """,
                    "欢迎来到墨屿——一个用于记录、整理与分享的个人博客。先从写下第一句话开始。",
                    null, life.getId(), tags1, ArticleStatus.PUBLISHED, true), admin);
            articleService.create(new ArticleRequest(
                    "Spring Boot 3 博客后端设计笔记",
                    """
                    # Spring Boot 3 博客后端设计笔记

                    这篇文章记录「墨屿」后端从需求到接口的几项关键取舍。

                    ## 分层与职责

                    | 层 | 职责 |
                    | --- | --- |
                    | Controller | 接收请求、校验参数、返回 JSON |
                    | Service | 业务规则与事务边界 |
                    | Repository | 数据访问与分页查询 |

                    ## 认证方案

                    采用 **Spring Security + JWT** 的无状态认证。过滤器解析 `Authorization: Bearer <token>`，再把用户放入安全上下文。

                    ## 文章与标签

                    文章和标签是多对多关系，通过 `article_tags` 中间表维护。删除文章前先清理评论，再删除文章。

                    ```java
                    @PreAuthorize("hasRole('ADMIN')")
                    public OverviewDto overview() { ... }
                    ```

                    ## 接下来还可以做什么

                    1. 为热门文章增加缓存
                    2. 增加图片上传与对象存储
                    3. 引入全文检索提升搜索体验
                    """,
                    "从分层结构、JWT 认证到多对多标签关系，梳理博客后端的核心设计。",
                    null, backend.getId(), new LinkedHashSet<>(List.of("Java", "Spring Boot", "MySQL")),
                    ArticleStatus.PUBLISHED, true), admin);
            articleService.create(new ArticleRequest(
                    "Vue 3 组合式 API：让管理台更好用",
                    """
                    # Vue 3 组合式 API：让管理台更好用

                    Vue 3 的 `setup` 让我们可以按业务关注点组织代码，而不是把状态散落在各个选项里。

                    ## 一个小例子

                    ```javascript
                    const loading = ref(false)
                    const articles = ref([])
                    async function load() {
                      loading.value = true
                      try { articles.value = await api.getArticles() }
                      finally { loading.value = false }
                    }
                    ```

                    ## 体验细节

                    - 使用 `loading` 与空状态，避免用户面对空白页面
                    - 错误提示统一来自后端返回的 `message`
                    - 表单提交时禁用按钮，防止重复提交

                    好的管理台不只是“能用”，而是让每一步操作都有回应。
                    """,
                    "从响应式状态到加载反馈，记录用 Vue 3 组合式 API 搭建管理界面的几个小实践。",
                    null, frontend.getId(), new LinkedHashSet<>(List.of("Vue 3", "学习方法")),
                    ArticleStatus.PUBLISHED, false), admin);
            log.info("已写入 {} 篇示例文章", articleRepository.count());
        }
        log.info("墨屿博客初始化完成，管理员账号: {}", adminUsername);
    }

    private User createAdmin() {
        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setEmail(adminEmail);
        admin.setDisplayName("墨屿站长");
        admin.setBio("在代码与文字之间，搭建自己的小小岛屿。");
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        return userRepository.saveAndFlush(admin);
    }

    private Category ensureCategory(String name, String slug, String description, String color) {
        return categoryRepository.findBySlug(slug).orElseGet(() -> {
            Category category = new Category();
            category.setName(name);
            category.setSlug(slug);
            category.setDescription(description);
            category.setColor(color);
            return categoryRepository.saveAndFlush(category);
        });
    }

    private Tag ensureTag(String name) {
        return tagRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Tag tag = new Tag();
            tag.setName(name);
            tag.setSlug(com.moyu.blog.util.SlugUtils.slugify(name));
            return tagRepository.saveAndFlush(tag);
        });
    }
}
