package com.gnust.academicbacked.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtUtil {

    private Algorithm getAlgorithm() {
        String secret = "<YOUR_JWT_SECRET>";
        return Algorithm.HMAC256(secret);
    }

    /**
     * 生成访问令牌
     */
    public String generateToken(String mobile, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "access");
        //claims.put("role", role);

        // 设置过期时间为7天
        long expiration = 7*24*60*60*1000;

        return JWT.create()
                .withSubject(mobile)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
                .withPayload(claims)
                .sign(getAlgorithm());
    }

    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(String mobile) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");

        // 设置过期时间为7天
        long refreshExpiration = 7L*24*60*60*1000;

        return JWT.create()
                .withSubject(mobile)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + refreshExpiration))
                .withPayload(claims)
                .sign(getAlgorithm());
    }

    /**
     * 从令牌中获取手机号
     */
    public String getMobileFromToken(String token) {
        try {
            DecodedJWT jwt = verifyToken(token);
            return jwt.getSubject();
        } catch (JWTVerificationException e) {
            return null;
        }
    }

    /**
     * 验证令牌是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            DecodedJWT jwt = verifyToken(token);
            return jwt.getExpiresAt().before(new Date());
        } catch (JWTVerificationException e) {
            return true;
        }
    }

    /**
     * 验证令牌
     */
    public DecodedJWT verifyToken(String token) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(getAlgorithm()).build();
        return verifier.verify(token);
    }
}


