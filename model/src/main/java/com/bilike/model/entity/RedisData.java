package com.bilike.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Redis 缓存数据包装对象，附带逻辑过期时间。
 */
@Data
public class RedisData {
    private LocalDateTime expireTime;
    private Object data;
}