package com.bilike.web;

import com.bilike.common.utils.CodeGen;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CodeGenTest 组件。
 */
class CodeGenTest {

    /**
     * 验证生成六位不可预测验证码。
     */
    @Test
    void generatesSixDigitUnpredictableCodes() {
        Set<Integer> codes = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            int code = CodeGen.generatedCode(6);
            assertTrue(code >= 100000 && code <= 999999, "out of 6-digit range: " + code);
            codes.add(code);
        }
        assertTrue(codes.size() > 180, "codes are not sufficiently random: " + codes.size());
        assertEquals(6, String.valueOf(CodeGen.generatedCode(6)).length());
    }
}
