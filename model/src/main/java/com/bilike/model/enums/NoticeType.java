package com.bilike.model.enums;

/**
 * 通知类型枚举。
 */
public enum NoticeType {

    DYNAMIC((byte) 0),
    COMMENT((byte) 1),
    LIKE((byte) 2),
    CHAT((byte) 3);

    /**
     * 缓存值
     */
    private final byte value;

    NoticeType(byte value) {
        this.value = value;
    }

    /**
     * 获取通知类型对应的整数值。
     *
     * @return byte对象
     */
    public byte getValue() {
        return value;
    }

    /**
     * 根据整数值获取通知类型。
     *
     * @param value 缓存值
     * @return 通知对象
     */
    public static NoticeType fromValue(byte value) {
        for (NoticeType type : NoticeType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid value for NoticeType: " + value);
    }
}
