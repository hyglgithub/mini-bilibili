package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.VideoCollections;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 视频收藏夹表 Mapper 接口。
 */
public interface VideoCollectionsMapper extends BaseMapper<VideoCollections> {

    /**
     * 获取收藏夹ID。
     *
     * @param userId 用户 ID
     * @return 对象列表
     */
    @Select("select id from video_collection where user_id = #{userId}")
    List<Integer> getAllCollectionId(Long userId);

    /**
     * 查询当前用户的全部收藏夹。
     *
     * @param userId 用户 ID
     * @return 视频列表
     */
    @Select("select * from video_collection where user_id = #{userId}")
    List<VideoCollections> getCollectionList(Long userId);

    /**
     * 删除指定收藏夹。
     *
     * @param collectionId 收藏夹 ID
     * @param userId 用户 ID
     * @return 是否执行成功
     */
    @Delete("delete from video_collection where user_id = #{userId} and id = #{collectionId}")
    Boolean deleteCollection(Integer collectionId, Long userId);
}
