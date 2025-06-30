package org.example.reading_online.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 * 功能：提供字符串的MD5加密能力
 * 注意：MD5为单向加密算法，适用于非敏感数据加密，不建议用于密码存储
 */
public class MD5 {

    /**
     * 生成MD5加密字符串
     * @param plainText 明文（需要加密的原始字符串）
     * @return 32位小写MD5加密字符串
     * @throws IllegalArgumentException 空字符串校验
     */
    public static String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            throw new IllegalArgumentException("加密内容不能为空");
        }

        try {
            // 创建MessageDigest实例
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 计算哈希值
            byte[] digest = md.digest(plainText.getBytes());

            // 将字节数组转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // 理论上不会发生，因为MD5是Java标准算法
            throw new RuntimeException("MD5算法不可用", e);
        }
    }

    /**
     * 带盐值的增强加密（推荐使用）
     * @param plainText 明文
     * @param salt 盐值（建议使用唯一值）
     * @return 加密后的字符串
     */
    public static String encryptWithSalt(String plainText, String salt) {
        return encrypt(plainText + "{" + salt + "}");
    }
}