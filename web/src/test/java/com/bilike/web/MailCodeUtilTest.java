package com.bilike.web;

import com.bilike.common.utils.MailCodeUtil;
import com.bilike.common.utils.MailUtil;
import com.bilike.common.utils.RedisCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MailCodeUtilTest 组件。
 */
class MailCodeUtilTest {

    /**
     * 验证码
     */
    private MailCodeUtil mailCodeUtil;
    /**
     * 验证码
     */
    private AtomicReference<String> storedCode;
    /**
     * 已发送邮件正文
     */
    private AtomicReference<String> sentText;

    /**
     * 初始化测试环境。
     */
    @BeforeEach
    void setUp() {
        storedCode = new AtomicReference<>();
        sentText = new AtomicReference<>();
        RLock lock = (RLock) Proxy.newProxyInstance(RLock.class.getClassLoader(),
                new Class<?>[]{RLock.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "tryLock" -> true;
                    case "isHeldByCurrentThread" -> true;
                    case "unlock" -> null;
                    default -> null;
                });
        RedissonClient redisson = (RedissonClient) Proxy.newProxyInstance(RedissonClient.class.getClassLoader(),
                new Class<?>[]{RedissonClient.class}, (proxy, method, args) ->
                        "getLock".equals(method.getName()) ? lock : null);
        RedisCache cache = new RedisCache() {
            @Override
            public <T> void setCacheObject(String key, T value, Long timeout, java.util.concurrent.TimeUnit unit) {
                storedCode.set(String.valueOf(value));
            }

            @Override
            public <T> T getCacheObject(String key) {
                return (T) storedCode.get();
            }
        };
        MailUtil mail = new MailUtil() {
            @Override
            public void send(String mailTo, String subject, String text) {
                sentText.set(text);
            }
        };

        mailCodeUtil = new MailCodeUtil();
        ReflectionTestUtils.setField(mailCodeUtil, "redissonClient", redisson);
        ReflectionTestUtils.setField(mailCodeUtil, "redisCache", cache);
        ReflectionTestUtils.setField(mailCodeUtil, "mailUtil", mail);
    }

    /**
     * 验证随机六位验证码生成与校验。
     */
    @Test
    void sendsRandomSixDigitCodeAndValidatesIt() throws Exception {
        assertEquals(200, mailCodeUtil.sendCode("test@example.com").getCode());
        String first = storedCode.get();
        assertNotNull(first);
        assertTrue(first.matches("\\d{6}"), "code must be 6 digits: " + first);
        assertTrue(sentText.get().contains(first), "mail body must contain generated code");
        assertTrue(mailCodeUtil.checkCode("test@example.com", first));
        assertFalse(mailCodeUtil.checkCode("test@example.com", "000000".equals(first) ? "111111" : "000000"));

        assertEquals(200, mailCodeUtil.sendCode("test@example.com").getCode());
        assertNotEquals(first, storedCode.get(), "consecutive codes must not be a fixed constant");
    }
}
