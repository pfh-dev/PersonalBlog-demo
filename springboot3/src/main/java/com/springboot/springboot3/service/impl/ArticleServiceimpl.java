package com.springboot.springboot3.service.impl;

import com.github.pagehelper.PageHelper;

import com.github.pagehelper.PageInfo;
import com.springboot.springboot3.mapper.ArticleMapper;
import com.springboot.springboot3.mapper.CategoryMapper;
import com.springboot.springboot3.pojo.Article;
import com.springboot.springboot3.pojo.Category;
import com.springboot.springboot3.pojo.PageBean;
import com.springboot.springboot3.service.ArticleService;
import com.springboot.springboot3.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Map;


@Service
public class ArticleServiceimpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public void add(Article article) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        // 校验分类存在且属于当前用户，避免把文章挂到别的用户分类下
        checkCategory(article.getCategoryId(), userId);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        article.setCreateUser(userId);
        articleMapper.add(article);
    }

    @Override
    public PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        //1.创建pagebean对象
        PageBean<Article> pb = new PageBean<>();
        //2.分页查询
        PageHelper.startPage(pageNum, pageSize);

        //3.调用mapper
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.list(userId, categoryId, state);
        PageInfo<Article> pageInfo = new PageInfo<>(as);
        pb.setTotal(pageInfo.getTotal());
        pb.setItems(pageInfo.getList());
        return pb;
    }

    @Override
    public Article findById(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return articleMapper.findById(userId, id);
    }

    @Override
    public void update(Article article) {
        // 归属条件写在 SQL 中，影响行数为 0 说明文章不存在或不属于当前用户，必须显式报错
        int rows = articleMapper.update(article);
        if (rows == 0) {
            throw new RuntimeException("文章不存在或无权修改");
        }
    }

    @Override
    public boolean delete(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return articleMapper.deleteById(userId, id) > 0;
    }

    private void checkCategory(Integer categoryId, Integer userId) {
        if (categoryId == null) {
            throw new RuntimeException("请选择文章分类");
        }
        Category category = categoryMapper.findById(categoryId);
        if (category == null || !userId.equals(category.getCreateUser())) {
            throw new RuntimeException("分类不存在或不属于当前用户");
        }
    }

    @Override
    public PageBean<Article> listPublished(Integer pageNum, Integer pageSize, Integer categoryId, String keyword) {
        PageBean<Article> pb = new PageBean<>();
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleMapper.listPublished(categoryId, keyword);
        PageInfo<Article> pageInfo = new PageInfo<>(list);
        pb.setTotal(pageInfo.getTotal());
        pb.setItems(pageInfo.getList());
        return pb;
    }

    @Override
    public Article findPublishedById(Integer id) {
        return articleMapper.findPublishedById(id);
    }
}
