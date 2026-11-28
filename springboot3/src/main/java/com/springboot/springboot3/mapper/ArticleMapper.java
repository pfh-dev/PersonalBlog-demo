package com.springboot.springboot3.mapper;

import com.springboot.springboot3.pojo.Article;
import org.apache.ibatis.annotations.*;

import java.awt.*;
import java.util.List;

@Mapper
public interface ArticleMapper {


    @Insert("insert into article(title, content, cover_img, state, category_id, create_user, create_time, update_time) " +
            "values (#{title},#{content},#{coverImg},#{state},#{categoryId},#{createUser},#{createTime},#{updateTime})")
    void add(Article article);  //新增

    List<Article> list(Integer userId, Integer categoryId, String state);               //分页查询以及模糊匹配

    @Select("select * from article where id=#{id} and create_user=#{userId}")
    Article findById(Integer userId,Integer id);

    @Update("update article set title=#{title},content=#{content},cover_img=#{coverImg},state=#{state},category_id=#{categoryId},update_time=now() where id = #{id} and create_user=#{createUser}")
    int update(Article article);


    @Delete("delete from article where id=#{id} and create_user=#{userId};")
    int deleteById(Integer userId, Integer id);

    @Select("select count(*) from article where category_id = #{categoryId}")
    int countByCategoryId(Integer categoryId);

    // ------------------------- 前台（免登录）查询 -------------------------

    /** 已发布文章的分页查询，可按分类与关键词过滤，并带出分类名与作者昵称 */
    List<Article> listPublished(@Param("categoryId") Integer categoryId, @Param("keyword") String keyword);

    /** 前台文章详情：只返回已发布文章 */
    @Select("select a.*, c.category_name as categoryName, u.nickname as authorName " +
            "from article a join category c on a.category_id = c.id join `user` u on a.create_user = u.id " +
            "where a.id = #{id} and a.state = '已发布'")
    Article findPublishedById(Integer id);
}
