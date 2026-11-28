package com.springboot.springboot3.service;

import com.springboot.springboot3.pojo.User;

public interface UserService {

    User findByUserName(String username);   //根据用户名查询用户

    //登录
    void register(String username, String password);    //注册

    void update(User user);    //更新

    void updateAvatar(String avatarUrl);    //更新头像

    void updatePwd(String newPwd);  //修改密码
}
