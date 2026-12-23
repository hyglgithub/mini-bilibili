package com.bilike.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * 用户行为位图实体，按标签维度存储用户集合。
 */
@Data
@TableName("user_behavior_bitmap")
public class ProductUserBitmap {

    /**
     * 主键字段映射
     */
    @TableId("product_id")
    private Integer productId;

    /**
     * BLOB字段映射
     */
    @TableField("bitmap_data")
    private byte[] bitmapData;
}
