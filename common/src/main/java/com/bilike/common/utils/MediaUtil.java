package com.bilike.common.utils;

import org.springframework.stereotype.Component;

/**
 * 媒资文件处理工具。
 */
@Component
public class MediaUtil {

    /**
     * 对象存储服务地址
     */
    private String endpoint = "http://159.75.174.133:9000";

    /**
     * 拼接媒资文件的完整访问地址。
     *
     * @param url 访问地址
     * @return 字符串结果
     */
    public String getTotalUrl(String url){
        return endpoint + url;
    }
}
