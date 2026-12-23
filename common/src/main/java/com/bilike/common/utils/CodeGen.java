package com.bilike.common.utils;

import java.security.SecureRandom;

/**
 * 验证码生成工具，基于安全随机数生成数字或字母验证码。
 */
public class CodeGen {

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 生成随机验证码。
     *
     * @param count 数量
     * @return 随机验证码
     */
    public static int generatedCode(int count) {
        int bound = (int) Math.pow(10, count - 1);
        return bound + RANDOM.nextInt(bound * 9);
    }
}
