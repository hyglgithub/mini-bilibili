package com.bilike.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 内容审核工具（本地放行版）。
 *
 * 原实现对接阿里云内容安全（green20220302），本地开发/无云环境不可用。
 * 现改为纯本地放行：所有审核方法直接通过，不依赖任何外部服务。
 * 方法签名保持不变，调用方无需改动；后续如需恢复审核，可在此接入本地敏感词库或其它实现。
 */
@Slf4j
@Component
public class ModerationUtil {

    /**
     * 文本审核：本地放行
     */
    public Boolean textModerate(String text) {
        return true;
    }

    /**
     * 图片审核：本地放行
     */
    public Boolean imageModerate(String imageUrl) {
        return true;
    }

    /**
     * 提交视频审核任务：本地放行，不产生异步任务
     *
     * @return 返回 null 表示无需审核
     */
    public String videoModerateFirst(String videoUrl) {
        log.info("本地放行模式：跳过视频审核提交, url={}", videoUrl);
        return null;
    }

    /**
     * 获取视频审核结果：本地放行，始终通过
     */
    public String videoModerateSecond(String taskId) {
        return "SUCCESS";
    }
}
