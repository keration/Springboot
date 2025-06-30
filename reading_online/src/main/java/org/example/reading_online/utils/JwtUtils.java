package org.example.reading_online.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class JwtUtils {

    @Value("LCAYjrS0TgwpVsMi3XjM4j5bifkOac+LjCtC5AHOiQg=LCAYjrS0TgwpVsMi3XjM4j5bifkOac+LjCtC5AHOiQg=")
    private String secret;

    // 返回过期时间（单位：毫秒）
    @Getter
    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        if (keyBytes.length < 64) {
            throw new IllegalArgumentException("密钥长度不足512位，当前长度: " + (keyBytes.length*8) + "位");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 生成 Token（基础版本）
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS512) // 显式指定算法
                .compact();
    }

    // 生成 Token（带角色扩展）
    public String generateToken(String username, List<String> roles) {
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    // 增强型Token生成
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("roles", userDetails.getAuthorities())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())              // 替换setSigningKey
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // 改进的Token解析方法
//    public Claims parseToken(String token) {
//        return Jwts.parser()
//                .verifyWith(getSigningKey())
//                .build()
//                .parseSignedClaims(token)
//                .getPayload();
//    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (MalformedJwtException ex) {
            log.error("无效的JWT结构");
        } catch (ExpiredJwtException ex) {
            log.error("过期的JWT");
        } catch (UnsupportedJwtException ex) {
            log.error("不支持的JWT格式");
        } catch (IllegalArgumentException ex) {
            log.error("空Token");
        }
        return false;
    }
}