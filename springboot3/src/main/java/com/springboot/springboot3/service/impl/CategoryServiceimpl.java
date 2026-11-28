package com.springboot.springboot3.service.impl;

import com.springboot.springboot3.mapper.ArticleMapper;
import com.springboot.springboot3.mapper.CategoryMapper;
import com.springboot.springboot3.pojo.Category;
import com.springboot.springboot3.service.CategoryService;
import com.springboot.springboot3.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceimpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public void add(Category category) {    //添加文章分类
        //补充属性值
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        category.setCreateUser(userId);
        categoryMapper.add(category);
    }

    @Override
    public List<Category> list() {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return categoryMapper.list(userId);
    }

    @Override
    public Category findById(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        Category category = categoryMapper.findById(id);
        if (category == null || !userId.equals(category.getCreateUser())) {
            throw new RuntimeException("分类不存在或无权访问");
        }
        return category;
    }

    @Override
    public void update(Category category) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        // 先查归属，避免影响行数为 0 时静默失败
        Category exists = categoryMapper.findById(category.getId());
        if (exists == null) {
            throw new RuntimeException("分类不存在");
        }
        if (!userId.equals(exists.getCreateUser())) {
            throw new RuntimeException("修改失败，这不是你的文章分类");
        }
        category.setCreateUser(userId);
        category.setUpdateTime(LocalDateTime.now());
        int rows = categoryMapper.update(category);
        if (rows == 0) {
            throw new RuntimeException("修改失败，请稍后重试");
        }
    }

    @Override
    public void delete(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        Category byId = categoryMapper.findById(id);
        if (byId == null) {
            throw new RuntimeException("分类不存在");
        }
        if (!userId.equals(byId.getCreateUser())) {
            throw new RuntimeException("删除失败，这不是你的文章分类");
        }
        // 引用完整性：分类下仍有文章时拒绝删除，避免出现孤儿文章
        int count = articleMapper.countByCategoryId(id);
        if (count > 0) {
            throw new RuntimeException("该分类下还有 " + count + " 篇文章，请先移除或改分类后再删除");
        }
        if (categoryMapper.delete(id, userId) == 0) {
            throw new RuntimeException("删除失败，请稍后重试");
        }
    }

    @Override
    public List<Category> listAllPublic() {
        return categoryMapper.listAll();
    }

}
