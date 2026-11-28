-- =============================================================
-- 个人博客管理系统 数据库初始化脚本
-- 数据库：big    字符集：utf8mb4
-- 执行方式：mysql -uroot -p < sql/blog.sql
-- =============================================================

CREATE DATABASE IF NOT EXISTS big DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE big;

-- ------------------------------------------------------------
-- 用户表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(20)  NOT NULL COMMENT '登录名',
    `password`    VARCHAR(64)  NOT NULL COMMENT 'MD5 口令摘要',
    `nickname`    VARCHAR(20)  NOT NULL COMMENT '昵称',
    `email`       VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    `user_pic`    VARCHAR(255) DEFAULT NULL COMMENT '头像 URL',
    `create_time` DATETIME     NOT NULL COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- ------------------------------------------------------------
-- 文章分类表（按用户隔离）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `category` (
    `id`            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `category_name` VARCHAR(32)  NOT NULL COMMENT '分类名称',
    `category_alias` VARCHAR(32) NOT NULL COMMENT '分类别名',
    `create_user`   INT UNSIGNED NOT NULL COMMENT '创建人',
    `create_time`   DATETIME     NOT NULL COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_user` (`create_user`),
    CONSTRAINT `fk_category_user` FOREIGN KEY (`create_user`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='文章分类表';

-- ------------------------------------------------------------
-- 文章表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `article` (
    `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title`       VARCHAR(100) NOT NULL COMMENT '标题',
    `content`     LONGTEXT     NOT NULL COMMENT '正文（富文本 HTML）',
    `cover_img`   VARCHAR(255) NOT NULL COMMENT '封面 URL',
    `state`       VARCHAR(5)   NOT NULL DEFAULT '草稿' COMMENT '状态：已发布 / 草稿',
    `category_id` INT UNSIGNED NOT NULL COMMENT '分类 id',
    `create_user` INT UNSIGNED NOT NULL COMMENT '作者 id',
    `create_time` DATETIME     NOT NULL COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_article_user` (`create_user`),
    KEY `idx_article_category` (`category_id`),
    KEY `idx_article_state` (`state`),
    CONSTRAINT `fk_article_user` FOREIGN KEY (`create_user`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='文章表';

-- ------------------------------------------------------------
-- 演示数据：账号 demo / 123456（摘要为 MD5，用于课堂演示）
-- ------------------------------------------------------------
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `email`, `user_pic`, `create_time`, `update_time`)
VALUES (1, 'demo', 'e10adc3949ba59abbe56e057f20f883e', '演示账号', 'demo@blog.local', NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE `username` = `username`;

INSERT INTO `category` (`id`, `category_name`, `category_alias`, `create_user`, `create_time`, `update_time`)
VALUES (1, '后端开发', 'backend', 1, NOW(), NOW()),
       (2, '前端开发', 'frontend', 1, NOW(), NOW()),
       (3, '学习笔记', 'notes', 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE `category_name` = VALUES(`category_name`);

INSERT INTO `article` (`id`, `title`, `content`, `cover_img`, `state`, `category_id`, `create_user`, `create_time`, `update_time`)
VALUES (1, 'Spring Boot 分层设计实践',
        '<p>Controller 负责协议转换，Service 承载事务与业务规则，Mapper 只做数据访问。</p>',
        'https://picsum.photos/seed/spring/800/400', '已发布', 1, 1, NOW(), NOW()),
       (2, 'Vue 3 组合式 API 入门',
        '<p>用 setup 语法组织状态、计算属性与请求调用，配合 Pinia 管理登录态。</p>',
        'https://picsum.photos/seed/vue/800/400', '已发布', 2, 1, NOW(), NOW()),
       (3, '大作业需求分析草稿',
        '<p>待补充用例规约与验收标准。</p>',
        'https://picsum.photos/seed/draft/800/400', '草稿', 3, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE `title` = VALUES(`title`);
