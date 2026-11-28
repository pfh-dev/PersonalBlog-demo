package com.springboot.springboot3.util;

import com.springboot.springboot3.pojo.Result;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtil {

    private static final String SECRET_KEY = "c3ByaW5nYm9vdDM=";    //密钥

    //生成令牌
    public static String generateJwt(Map<String,Object> claimsMap){
        String token = Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .addClaims(claimsMap)
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 12))
                .compact();
        return token;
    }

    //解析令牌
    public static Claims parseToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)  // 指定密钥
                .parseClaimsJws(token)  // 解析令牌
                .getBody();// 获取令牌的主体内容
        return claims;
    }
}
