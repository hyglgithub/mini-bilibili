package com.bilike.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 内容审核工具（本地放行版）。
 */
@Slf4j
@Component
public class ModerationUtil {

    /**
     * 对文本内容执行安全审核。
     *
     * @param text text 参数
     * @return 是否执行成功
     */
    public Boolean textModerate(String text) {
        return true;
    }

    /**
     * 对图片内容执行安全审核。
     *
     * @param imageUrl imageUrl 参数
     * @return 是否执行成功
     */
    public Boolean imageModerate(String imageUrl) {
        return true;
    }

    /**
     * 执行视频初审。
     *
     * @param videoUrl 视频
     * @return null 表示无需审核
     */
    public String videoModerateFirst(String videoUrl) {
        log.info("本地放行模式：跳过视频审核提交, url={}", videoUrl);
        return null;
    }

    /**
     * 执行视频复审。
     *
     * @param taskId 任务
     * @return 字符串结果
     */
    public String videoModerateSecond(String taskId) {
        return "SUCCESS";
    }
}
