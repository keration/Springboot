package org.example.reading_online.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Deprecated
public class MD5 {

    private MD5() {
        throw new IllegalStateException("工具类禁止实例化");
    }

    @Deprecated
    public static String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            throw new IllegalArgumentException("加密内容不能为空");
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(plainText.getBytes());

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
            throw new RuntimeException("MD5算法不可用", e);
        }
    }

    @Deprecated
    public static String encryptWithSalt(String plainText, String salt) {
        return encrypt(plainText + "{" + salt + "}");
    }
}
