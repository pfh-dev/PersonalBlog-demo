package com.springboot.springboot3.mapper;

import com.springboot.springboot3.pojo.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Insert("insert into category(category_name, category_alias, create_user, create_time, update_time) " +
            "values (#{categoryName},#{categoryAlias},#{createUser},#{createTime},#{updateTime})")
    void add(Category category);    //新增文章分类

    @Select("select * from category where create_user=#{userId} order by id desc")
    List<Category> list(Integer userId);    //查询当前用户的所有分类

    @Select("select * from category order by id desc")
    List<Category> listAll();               //前台分类筛选：返回全部分类

    @Select("select * from category where id = #{id}")
    Category findById(Integer id);  //根据分类id查询

    @Update("update category set category_name=#{categoryName},category_alias=#{categoryAlias},update_time=#{updateTime} " +
            "where id=#{id} and create_user=#{createUser}")
    int update(Category category);

    @Delete("delete from category where id=#{id} and create_user=#{userId}")
    int delete(@Param("id") Integer id, @Param("userId") Integer userId);
}
