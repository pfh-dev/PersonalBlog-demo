package com.springboot.springboot3.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 线程上下文工具测试：验证写入、读取与清理，防止线程复用时用户信息串号。
 */
class ThreadLocalUtilTest {

    @Test
    @DisplayName("set 之后可以取出同一个对象，remove 之后为空")
    void setGetRemove() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1);
        claims.put("username", "demo");

        ThreadLocalUtil.set(claims);
        Map<String, Object> current = ThreadLocalUtil.get();
        assertEquals("demo", current.get("username"));

        ThreadLocalUtil.remove();
        assertNull(ThreadLocalUtil.get());
    }
}
