package com.springboot.springboot3.controller;

import com.springboot.springboot3.pojo.Article;
import com.springboot.springboot3.pojo.PageBean;
import com.springboot.springboot3.pojo.Result;
import com.springboot.springboot3.service.ArticleService;
import com.springboot.springboot3.util.ThreadLocalUtil;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/article")
@Validated
public class ArticleController {

    @Autowired
    private ArticleService articleService;


    @PostMapping
    public Result add(@RequestBody @Validated Article article){
        articleService.add(article);
        return Result.success();
    }

    @GetMapping
    public Result<PageBean<Article>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String state) {
        PageBean<Article> pb = articleService.list(pageNum, pageSize, categoryId, state);
        return Result.success(pb);
    }

    @GetMapping("/articleById")
    public Result<Article> findById(@RequestParam @NotNull Integer id) {
        Article article = articleService.findById(id);
        if (article != null) {
            return Result.success(article);
        }
        return Result.error("文章不存在");
    }


    @PutMapping
    public Result update(@RequestBody @Validated Article article){
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        article.setCreateUser(userId);
        articleService.update(article);
        return Result.success();
    }

    @DeleteMapping
    public Result deleteById(@RequestParam @NotNull Integer id) {
        if (articleService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除失败，请查看文章是否存在并确认是否是您的文章");
    }

    // ==================== 前台（免登录）接口 ====================

    /**
     * 前台文章列表：只返回“已发布”的文章，不限作者，可按分类与关键词过滤。
     * 供游客浏览使用，因此不在 LoginInterceptor 的拦截范围内。
     */
    @GetMapping("/public/list")
    public Result<PageBean<Article>> publicList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "9") Integer pageSize,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.success(articleService.listPublished(pageNum, pageSize, categoryId, keyword));
    }

    /** 前台文章详情：草稿或不存在时统一返回“文章不存在” */
    @GetMapping("/public/detail/{id}")
    public Result<Article> publicDetail(@PathVariable @NotNull Integer id) {
        Article article = articleService.findPublishedById(id);
        if (article == null) {
            return Result.error("文章不存在或尚未发布");
        }
        return Result.success(article);
    }

}
