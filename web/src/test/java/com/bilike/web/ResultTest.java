package com.bilike.web;

import com.bilike.common.utils.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 统一响应体单元测试。
 */
class ResultTest {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * 验证成功响应携带数据与提示信息。
     */
    @Test
    void okReturnsSuccessWithDataAndMsg() throws Exception {
        Result result = Result.ok(Map.of("id", 1));
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMsg());
        assertEquals(Map.of("id", 1), result.getData());

        Map<?, ?> json = mapper.readValue(mapper.writeValueAsString(result), Map.class);
        assertEquals(Set.of("code", "msg", "data"), json.keySet());
    }

    /**
     * 验证字符串数据不会被误当作提示信息。
     */
    @Test
    void stringDataGoesIntoDataNotMsg() {
        Result result = Result.ok("/api/media/stream/abc");
        assertEquals("操作成功", result.getMsg());
        assertEquals("/api/media/stream/abc", result.getData());
    }

    /**
     * 验证失败响应携带业务错误提示。
     */
    @Test
    void failedCarriesBusinessMessage() throws Exception {
        Result result = Result.failed("视频不存在");
        assertEquals(500, result.getCode());
        assertEquals("视频不存在", result.getMsg());
        assertNull(result.getData());

        Map<?, ?> json = mapper.readValue(mapper.writeValueAsString(result), Map.class);
        assertEquals(Set.of("code", "msg", "data"), json.keySet());
    }
}
