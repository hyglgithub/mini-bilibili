package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.Video;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 视频数据访问接口。
 */
@Mapper
public interface VideoMapper extends BaseMapper<Video> {

    /**
     * 获取视频。
     *
     * @param id 主键 ID
     * @return 对象列表
     */
    List<String> getVideoTags(Integer id);
}
