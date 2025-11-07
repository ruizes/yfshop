package com.yifeng.yfshop.common.dto.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 密码工具类
 * <p>Title: PasswordUtils</p>
 * <p>Description: 提供密码强度校验、BCrypt加密和验证功能</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 10:00
 */
public class PasswordUtils {
    private static final Logger logger = LoggerFactory.getLogger(PasswordUtils.class);
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 密码强度等级：0-初始，1-很弱，2-弱，3-安全，4-很安全
     */
    public enum PasswordStrength {
        INITIAL(0), VERY_WEAK(1), WEAK(2), SECURE(3), VERY_SECURE(4);
        private final int level;

        PasswordStrength(int level) {
            this.level = level;
        }

        public int getLevel() {
            return level;
        }
    }

    /**
     * 校验密码强度
     *
     * @param password 密码
     * @return 密码强度等级
     */
    public static PasswordStrength checkPasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            return PasswordStrength.VERY_WEAK;
        }

        int strength = 0;

        // 检查是否包含数字
        if (password.matches("(?=.*[0-9]).*")) {
            strength++;
        }

        // 检查是否包含小写字母
        if (password.matches("(?=.*[a-z]).*")) {
            strength++;
        }

        // 检查是否包含大写字母
        if (password.matches("(?=.*[A-Z]).*")) {
            strength++;
        }

        // 检查是否包含特殊字符
        if (password.matches("(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\|,.<>/?]).*")) {
            strength++;
        }

        // 根据强度等级返回结果
        switch (strength) {
            case 0:
            case 1:
                return PasswordStrength.VERY_WEAK;
            case 2:
                return PasswordStrength.WEAK;
            case 3:
                return PasswordStrength.SECURE;
            case 4:
                return PasswordStrength.VERY_SECURE;
            default:
                return PasswordStrength.VERY_SECURE;
        }
    }

    /**
     * 对密码进行BCrypt加密
     *
     * @param password 原始密码
     * @return 加密后的密码
     */
    public static String encodePassword(String password) {
        String encodedPassword = passwordEncoder.encode(password);
        logger.info("Password encrypted: {}", encodedPassword);
        return encodedPassword;
    }

    /**
     * 验证密码是否匹配
     *
     * @param rawPassword     原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        boolean isMatch = passwordEncoder.matches(rawPassword, encodedPassword);
        logger.info("Password match result: {}", isMatch);
        return isMatch;
    }

    /**
     * 生成双重加盐的BCrypt密码
     *
     * @param password 原始密码
     * @return 双重加盐加密后的密码
     */
    public static String encodeDoubleSaltPassword(String password) {
        // 第一次加密
        String firstEncoded = passwordEncoder.encode(password);
        // 第二次加密，使用第一次加密的结果作为盐的一部分
        String secondEncoded = passwordEncoder.encode(firstEncoded);
        logger.info("Double salt password encrypted: {}", secondEncoded);
        return secondEncoded;
    }

    /**
     * 验证双重加盐的密码
     *
     * @param rawPassword     原始密码
     * @param encodedPassword 双重加盐加密后的密码
     * @return 是否匹配
     */
    public static boolean matchesDoubleSaltPassword(String rawPassword, String encodedPassword) {
        // 验证时需要先对原始密码进行一次加密，再与双重加密的结果比较
        String firstEncoded = passwordEncoder.encode(rawPassword);
        boolean isMatch = passwordEncoder.matches(firstEncoded, encodedPassword);
        logger.info("Double salt password match result: {}", isMatch);
        return isMatch;
    }
}