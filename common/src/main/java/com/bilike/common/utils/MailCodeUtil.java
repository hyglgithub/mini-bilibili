package com.bilike.common.utils;

import com.bilike.model.constant.RedisConstants;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码生成与校验工具。
 */
@Slf4j
@Component
public class MailCodeUtil {

    /**
     * 邮件
     */
    @Resource
    MailUtil mailUtil;
    /**
     * 注入的redisson客户端
     */
    @Resource
    RedissonClient redissonClient;
    /**
     * 注入的 Redis 缓存工具
     */
    @Resource
    RedisCache redisCache;

    /**
     * 发送登录验证码。
     *
     * @param mailTo 邮件
     * @return 统一响应结果
     */
    public Result sendCode(String mailTo) throws InterruptedException {
        RLock lock = redissonClient.getLock("CodeLock:" + mailTo);
        if (!lock.tryLock(0, 60, TimeUnit.SECONDS)) {
            return Result.failed("请勿频繁发送验证码");
        }
        try {
            String code = String.valueOf(CodeGen.generatedCode(6));
            String subject = "验证码";
            String text = "您的验证码为：" + code + "，请在5分钟内完成验证。";
            mailUtil.send(mailTo, subject, text);
            redisCache.setCacheObject(RedisConstants.LOGIN_CODE_KEY + mailTo, code, 300L, TimeUnit.SECONDS);
            return Result.ok(null, "验证码已发送");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 校验邮箱验证码是否正确。
     *
     * @param mailTo 邮件
     * @param code 验证码
     * @return 是否执行成功
     */
    public boolean checkCode(String mailTo, String code) {
        String realCode = redisCache.getCacheObject(RedisConstants.LOGIN_CODE_KEY + mailTo);
        return realCode != null && Objects.equals(realCode, code);
    }
}
