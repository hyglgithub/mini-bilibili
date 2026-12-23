package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.VideoSection;
import org.apache.ibatis.annotations.Select;

/**
 * 视频分区表 Mapper 接口。
 */
public interface VideoSectionMapper extends BaseMapper<VideoSection> {

    /**
     * 获取视频分区名称。
     *
     * @param sectionId sectionId 参数
     * @return 字符串结果
     */
    @Select("select name from video_section where id = #{sectionId}")
    String getSectionName(Integer sectionId);
}
