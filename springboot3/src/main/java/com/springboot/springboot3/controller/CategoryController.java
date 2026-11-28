package com.springboot.springboot3.controller;

import com.springboot.springboot3.pojo.Category;
import com.springboot.springboot3.pojo.Result;
import com.springboot.springboot3.service.CategoryService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@Validated
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 新增分类。必须显式指定 Add 分组，否则 Default 分组校验不到 Add 组上的 @NotEmpty。
     */
    @PostMapping
    public Result add(@RequestBody @Validated(Category.Add.class) Category category) {
        categoryService.add(category);
        return Result.success();
    }

    @GetMapping
    public Result<List<Category>> list() {
        List<Category> cs = categoryService.list();
        return Result.success(cs);
    }

    @GetMapping("/detail")
    public Result<Category> detail(@RequestParam @NotNull Integer id) {
        Category c = categoryService.findById(id);
        return Result.success(c);
    }

    @PutMapping
    public Result update(@RequestBody @Validated(Category.Update.class) Category category) {
        categoryService.update(category);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestParam @NotNull Integer id) {
        categoryService.delete(id);
        return Result.success();
    }

    /** 前台分类筛选：免登录，返回全部分类 */
    @GetMapping("/public/list")
    public Result<List<Category>> publicList() {
        return Result.success(categoryService.listAllPublic());
    }
}
