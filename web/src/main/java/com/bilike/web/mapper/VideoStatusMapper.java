package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.VideoStatus;
import org.apache.ibatis.annotations.Select;

/**
 * 视频状态表 Mapper 接口。
 */
public interface VideoStatusMapper extends BaseMapper<VideoStatus> {

    /**
     * 获取状态名称。
     *
     * @param statusId 状态
     * @return 字符串结果
     */
    @Select("select name from video_status where id = #{statusId}")
    String getStatusName(Integer statusId);
}
