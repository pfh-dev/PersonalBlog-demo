package com.springboot.springboot3.service;

import com.springboot.springboot3.pojo.Category;

import java.util.List;

public interface CategoryService {

    void add(Category category);    //新增文章

    List<Category> list();  //列表查询


    Category findById(Integer id);  //根据id查询分类信息

    void update(Category category); //更新分类

    void delete(Integer id);    //删除文章分类

    /** 前台分类筛选：不做用户隔离，返回全部分类 */
    List<Category> listAllPublic();
}
