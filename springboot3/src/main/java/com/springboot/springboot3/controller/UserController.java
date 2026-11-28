package com.springboot.springboot3.controller;

import com.springboot.springboot3.pojo.Result;
import com.springboot.springboot3.pojo.User;
import com.springboot.springboot3.service.UserService;
import com.springboot.springboot3.util.JwtUtil;
import com.springboot.springboot3.util.Md5Util;
import com.springboot.springboot3.util.ThreadLocalUtil;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    //注册接口
    @PostMapping("/register")
    public Result register(@Pattern(regexp = "^\\S{5,16}$") String username,
                           @Pattern(regexp = "^\\S{5,16}$") String password) {
        User u = userService.findByUserName(username);
        if (u == null) { //没被占用，可以注册
            userService.register(username, password);
            return Result.success();
        }
        return Result.error("用户名已被占用");
    }

    //登录接口
    @PostMapping("/login")
    public Result<String> login(@Pattern(regexp = "^\\S{5,16}$") String username,
                                @Pattern(regexp = "^\\S{5,16}$") String password) {
        //根据用户名查询用户
        User loginUser = userService.findByUserName(username);
        if (loginUser == null) {
            return Result.error("用户名不存在");
        }
        //校验口令
        if (!Md5Util.getMD5String(password).equals(loginUser.getPassword())) {
            return Result.error("密码错误");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("id", loginUser.getId());
        map.put("username", loginUser.getUsername());
        String token = JwtUtil.generateJwt(map);
        //令牌写入 Redis，设置 12 小时过期，实现“退出登录 / 改密即失效”
        try {
            ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
            operations.set(token, token, 12, TimeUnit.HOURS);
        } catch (DataAccessException redisDown) {
            // 降级：Redis 故障时仍允许登录，拦截器改用 JWT 自身过期校验
            log.warn("Redis 不可用，登录令牌未登记：{}", redisDown.getMessage());
        }
        return Result.success(token);
    }

    //根据用户名查询用户信息接口
    @GetMapping("/userInfo")
    public Result<User> userInfo() {
        Map<String, Object> map = ThreadLocalUtil.get(); //获取当前线程中的登录信息
        String username = (String) map.get("username");
        User user = userService.findByUserName(username);
        return Result.success(user);
    }

    @PutMapping("/update")
    public Result update(@RequestBody @Validated User user) {
        // 以令牌中的用户 id 为准，防止请求体伪造 id 修改他人资料（越权）
        Map<String, Object> map = ThreadLocalUtil.get();
        user.setId((Integer) map.get("id"));
        userService.update(user);
        return Result.success();
    }

    @PatchMapping("/updateAvatar")
    public Result updateAvatar(@RequestParam @URL String avatarUrl) {
        userService.updateAvatar(avatarUrl);
        return Result.success();
    }

    /**
     * 修改密码。原实现把请求头写成了 @RequestHeader("Autowired")，
     * 导致接口始终 400 / 无法取得当前令牌，这里改回 Authorization。
     */
    @PatchMapping("/updatePwd")
    @Transactional
    public Result updatePwd(@RequestBody Map<String, String> params,
                            @RequestHeader("Authorization") String token) {
        //1.校验参数
        String oldPwd = params.get("old_pwd");
        String newPwd = params.get("new_pwd");
        String rePwd = params.get("re_pwd");
        if (!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)) {
            return Result.error("缺少必要的参数");
        }
        if (!newPwd.equals(rePwd)) {
            return Result.error("两次填写的密码不一样");
        }
        if (!newPwd.matches("^\\S{5,16}$")) {
            return Result.error("新密码长度需为 5-16 位非空字符");
        }
        //2.原密码是否正确
        Map<String, Object> map = ThreadLocalUtil.get();
        String username = (String) map.get("username");
        User loginUser = userService.findByUserName(username);
        if (loginUser == null || !loginUser.getPassword().equals(Md5Util.getMD5String(oldPwd))) {
            return Result.error("原密码不正确");
        }
        //3.更新密码并让当前令牌立即失效
        userService.updatePwd(newPwd);
        stringRedisTemplate.delete(token);
        return Result.success();
    }
}