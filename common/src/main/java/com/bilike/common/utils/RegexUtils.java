package com.bilike.common.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 正则校验工具，封装邮箱、手机号等格式校验。
 */
public class RegexUtils {
    /**
     * 判断手机号是否已注册或格式无效。
     *
     * @param phone 要校验的手机号
     * @return 是否执行成功
     */
    public static boolean isPhoneInvalid(String phone){
        return mismatch(phone, RegexPatterns.PHONE_REGEX);
    }
    /**
     * 判断邮箱是否已注册或格式无效。
     *
     * @param email 要校验的邮箱
     * @return 是否执行成功
     */
    public static boolean isEmailInvalid(String email){
        return mismatch(email, RegexPatterns.EMAIL_REGEX);
    }

    /**
     * 判断验证码是否无效。
     *
     * @param code 要校验的验证码
     * @return 是否执行成功
     */
    public static boolean isCodeInvalid(String code){
        return mismatch(code, RegexPatterns.VERIFY_CODE_REGEX);
    }

    // 校验是否不符合正则格式
    /**
     * 判断字符串是否不匹配指定正则。
     *
     * @param str 待校验字符串
     * @param regex 正则表达式
     * @return 是否执行成功
     */
    private static boolean mismatch(String str, String regex){
        if (StrUtil.isBlank(str)) {
            return true;
        }
        return !str.matches(regex);
    }
}
