package com.springboot.springboot3.interceptors;

import com.springboot.springboot3.util.JwtUtil;
import com.springboot.springboot3.util.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoginInterceptor.class);

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //令牌验证
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {  //如果不存在
            reject(response, "未登录，请先登录");
            return false;
        }

        try {
            Map<String, Object> claims;
            try {
                //redis 中必须存在同样的令牌，实现服务端可控的会话失效
                ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
                String redisToken = operations.get(token);
                if (redisToken == null) {   //令牌已失效
                    reject(response, "登录状态已过期，请重新登录");
                    return false;
                }
                claims = JwtUtil.parseToken(token);
            } catch (DataAccessException redisDown) {
                // 降级：Redis 不可用时仅依靠 JWT 自身的签名与过期时间校验，
                // 保证演示环境可用，代价是服务端无法立即注销令牌（记录在维护文档中）。
                log.warn("Redis 不可用，登录校验降级为 JWT 单校验：{}", redisDown.getMessage());
                claims = JwtUtil.parseToken(token);
            }
            ThreadLocalUtil.set(claims);    //把当前登录用户放入线程上下文
        } catch (Exception e) {
            reject(response, "登录状态异常，请重新登录");
            return false;
        }
        return true;
    }

    /**
     * 401 时返回统一的 JSON 响应体，前端据此给出明确提示而不是通用“服务器异常”。
     */
    private void reject(HttpServletResponse response, String message) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":1,\"message\":\"" + message + "\",\"data\":null}");
    }

    //业务完成之后执行
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                @Nullable Exception ex) throws Exception {
        //清空线程数据，避免线程池复用导致用户信息串号
        ThreadLocalUtil.remove();
    }
}
