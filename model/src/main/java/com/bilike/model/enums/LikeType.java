package com.bilike.model.enums;

/**
 * 点赞目标类型枚举。
 */
public enum LikeType {

    LIKE_DYNAMIC((byte) 0),
    LIKE_COMMENT((byte) 1),
    LIKE_VIDEO((byte) 2);

    /**
     * 缓存值
     */
    private final byte value;

    LikeType(byte value) {
        this.value = value;
    }

    /**
     * 获取点赞类型对应的整数值。
     *
     * @return byte对象
     */
    public byte getValue() {
        return value;
    }

    /**
     * 根据整数值获取点赞目标类型。
     *
     * @param value 缓存值
     * @return 点赞对象
     */
    public static LikeType fromValue(byte value) {
        for (LikeType type : LikeType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid value for LikeType: " + value);
    }
}
