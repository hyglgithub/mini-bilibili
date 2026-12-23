package com.bilike.web;

import com.bilike.common.utils.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void okReturnsSuccessWithDataAndMsg() throws Exception {
        Result result = Result.ok(Map.of("id", 1));
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMsg());
        assertEquals(Map.of("id", 1), result.getData());

        Map<?, ?> json = mapper.readValue(mapper.writeValueAsString(result), Map.class);
        assertEquals(Set.of("code", "msg", "data"), json.keySet());
    }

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
