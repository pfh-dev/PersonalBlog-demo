package com.springboot.springboot3.pojo;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 文章实体校验测试：覆盖标题长度、状态枚举、封面 URL、分类必填等规则。
 * 不依赖 Spring 容器与数据库，可在 CI 中稳定执行。
 */
class ArticleValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private Article validArticle() {
        Article article = new Article();
        article.setTitle("第一篇博客");
        article.setContent("<p>正文</p>");
        article.setCoverImg("http://localhost:8080/files/2026/11/cover.png");
        article.setState("已发布");
        article.setCategoryId(1);
        return article;
    }

    @Test
    @DisplayName("合法文章没有任何校验错误")
    void validArticleHasNoViolation() {
        assertTrue(validator.validate(validArticle()).isEmpty());
    }

    @Test
    @DisplayName("标题超长（超过 10 个字符）应当校验失败")
    void titleTooLong() {
        Article article = validArticle();
        article.setTitle("这是一个明显超过十个字符的标题");
        Set<ConstraintViolation<Article>> violations = validator.validate(article);
        assertEquals(1, violations.size());
        assertTrue(messages(violations).contains("title"));
    }

    @Test
    @DisplayName("状态只允许“已发布”或“草稿”")
    void invalidState() {
        Article article = validArticle();
        article.setState("待审核");
        assertTrue(messages(validator.validate(article)).contains("state"));
    }

    @Test
    @DisplayName("封面必须是合法 URL")
    void invalidCoverImg() {
        Article article = validArticle();
        article.setCoverImg("not-a-url");
        assertTrue(messages(validator.validate(article)).contains("coverImg"));
    }

    @Test
    @DisplayName("分类为空时校验失败")
    void nullCategory() {
        Article article = validArticle();
        article.setCategoryId(null);
        assertTrue(messages(validator.validate(article)).contains("categoryId"));
    }

    private String messages(Set<ConstraintViolation<Article>> violations) {
        return violations.stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.joining(","));
    }
}
