package com.bilike.web.mapper;

import com.bilike.model.entity.ProductUserBitmap;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.JdbcType;

/**
 * 用户位图数据访问接口。
 */
@Mapper
public interface ProductUserMapper {

    // 保存 RoaringBitmap 到数据库
    /**
     * 保存用户行为 RoaringBitmap 到数据库。
     *
     * @param bitmap 位图
     */
    @Insert("INSERT INTO user_behavior_bitmap (product_id, bitmap_data)" +
            "VALUES (#{productId}, #{bitmapData, jdbcType=BLOB})")
    void saveRoaringBitmap(ProductUserBitmap bitmap);

    // 从数据库获取 RoaringBitmap
    /**
     * 从数据库读取用户行为位图。
     *
     * @param productId productId 参数
     * @return 用户对象
     */
    @Select("SELECT * FROM user_behavior_bitmap WHERE product_id = #{productId}")
    @Results({
            @Result(column = "bitmap_data", property = "bitmapData", jdbcType = JdbcType.BLOB, typeHandler = org.apache.ibatis.type.BlobTypeHandler.class)
    })
    ProductUserBitmap getRoaringBitmap(@Param("productId") int productId);
}