package com.springboot.springboot3.service;

import com.springboot.springboot3.pojo.Article;
import com.springboot.springboot3.pojo.PageBean;

public interface ArticleService {
    void add(Article article);

    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);    //条件分页列表查询

    Article findById(Integer id); //查看文章信息

    void update(Article article);   //更新文章

    boolean delete(Integer id);

    // ------------------- 前台（免登录）-------------------

    /** 已发布文章分页查询：不限作者，可按分类与关键词过滤 */
    PageBean<Article> listPublished(Integer pageNum, Integer pageSize, Integer categoryId, String keyword);

    /** 已发布文章详情 */
    Article findPublishedById(Integer id);
}
