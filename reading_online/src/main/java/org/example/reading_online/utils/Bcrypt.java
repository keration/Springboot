package org.example.reading_online.utils;

import org.springframework.security.crypto.bcrypt.BCrypt;

/**
 * BCrypt 密码加密验证工具类
 * 功能：
 * 1. 密码加密（自动生成随机盐）
 * 2. 密码验证
 * 3. 加密强度控制
 */
public class Bcrypt {

    // 私有构造方法防止实例化
    private Bcrypt() {
        throw new IllegalStateException("工具类禁止实例化");
    }

    /**
     * 默认加密强度（log_rounds范围：4~31，值越大越安全但速度越慢）
     * 推荐值：生产环境使用10-12，测试环境使用4-6
     */
    private static final int DEFAULT_LOG_ROUNDS = 10;

    /**
     * 加密密码
     * @param plainPassword 明文密码
     * @return BCrypt哈希字符串（包含盐和加密结果）
     */
    public static String encode(String plainPassword) {
        try {
            return BCrypt.hashpw(plainPassword, BCrypt.gensalt(DEFAULT_LOG_ROUNDS));
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 验证密码
     * @param plainPassword 待验证的明文密码
     * @param hashedPassword 存储的BCrypt哈希值
     * @return 验证结果（true=匹配，false=不匹配）
     */
    public static boolean matches(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            // 处理无效的哈希值格式
            throw new IllegalArgumentException("无效的BCrypt哈希值", e);
        } catch (Exception e) {
            throw new RuntimeException("密码验证异常", e);
        }
    }

    /**
     * 自定义加密强度的加密方法
     * @param plainPassword 明文密码
     * @param logRounds 加密强度（4~31）
     * @return BCrypt哈希字符串
     */
    public static String encode(String plainPassword, int logRounds) {
        validateLogRounds(logRounds);
        try {
            return BCrypt.hashpw(plainPassword, BCrypt.gensalt(logRounds));
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    // 验证加密强度参数有效性
    private static void validateLogRounds(int logRounds) {
        if (logRounds < 4 || logRounds > 31) {
            throw new IllegalArgumentException("加密强度参数需在4~31之间");
        }
    }
}