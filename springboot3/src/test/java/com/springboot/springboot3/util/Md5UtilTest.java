package com.springboot.springboot3.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MD5 工具类单元测试：验证摘要结果与口令比对逻辑。
 */
class Md5UtilTest {

    @Test
    @DisplayName("常见口令的 MD5 摘要与标准值一致")
    void md5OfKnownPassword() {
        assertEquals("e10adc3949ba59abbe56e057f20f883e", Md5Util.getMD5String("123456"));
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", Md5Util.getMD5String(""));
    }

    @Test
    @DisplayName("相同输入得到相同摘要，不同输入得到不同摘要")
    void md5IsDeterministic() {
        assertEquals(Md5Util.getMD5String("blog2026"), Md5Util.getMD5String("blog2026"));
        assertFalse(Md5Util.getMD5String("blog2026").equals(Md5Util.getMD5String("blog2027")));
    }

    @Test
    @DisplayName("checkPassword 能正确比对明文与摘要")
    void checkPassword() {
        String digest = Md5Util.getMD5String("abc12345");
        assertTrue(Md5Util.checkPassword("abc12345", digest));
        assertFalse(Md5Util.checkPassword("abc12346", digest));
    }
}
