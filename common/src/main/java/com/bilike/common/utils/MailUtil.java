package com.bilike.common.utils;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;


/**
 * 邮件发送工具，本地模式仅记录日志而不连接 SMTP。
 */
@Slf4j
@Component
public class MailUtil {
    /**
     * 注入的邮件发送器
     */
    @Resource
    private JavaMailSender javaMailSender;

    /**
     * 发件人邮箱地址
     */
    @Value("${spring.mail.username:}")
    private String MAIL_FROM;

    /**
     * 本地模式：不发送 SMTP，仅打印日志（开发环境无邮件服务器）
     */
    @Value("${bili.mail.local-code:true}")
    private boolean localCode;


    /**
     * 发送邮件内容。
     *
     * @param MAIL_TO 邮件
     * @param MAIL_SUBJECT 邮件
     * @param MAIL_TEXT 邮件
     */
    public void send(String MAIL_TO, String MAIL_SUBJECT, String MAIL_TEXT) {
        if (localCode) {
            log.info("[本地邮件模式] 收件人={}, 主题={}, 内容={}", MAIL_TO, MAIL_SUBJECT, MAIL_TEXT);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        // 发件箱
        message.setFrom(MAIL_FROM);
        // 收件箱可以是多个，用 String[] 表示多个收件箱
        message.setTo(MAIL_TO);
        // 邮件主题
        message.setSubject(MAIL_SUBJECT);
        // 邮件正文
        message.setText(MAIL_TEXT);
        javaMailSender.send(message);
    }
}
