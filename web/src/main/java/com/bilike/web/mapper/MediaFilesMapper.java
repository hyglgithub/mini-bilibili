package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.MediaFiles;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 媒资信息 Mapper 接口。
 */
@Mapper
public interface MediaFilesMapper extends BaseMapper<MediaFiles> {


    /**
     * 拉取待内容审核的媒资文件。
     *
     * @param count 数量
     * @return 媒资列表
     */
    @Select("select * from media_file t where t.audit_status = '002003' and file_type = '001003' limit #{count}")
    List<MediaFiles> getMediaToBeModerationList(int count);

}
