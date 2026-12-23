package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.VideoType;
import org.apache.ibatis.annotations.Select;

/**
 * 视频类型表 Mapper 接口。
 */
public interface VideoTypeMapper extends BaseMapper<VideoType> {

    /**
     * 获取类型名称。
     *
     * @param typeId 类型
     * @return 字符串结果
     */
    @Select("select name from video_type where id = #{typeId}")
    String getTypeName(Integer typeId);
}
