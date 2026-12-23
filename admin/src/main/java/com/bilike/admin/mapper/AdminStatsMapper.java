package com.bilike.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 管理端统计数据访问接口。
 */
@Mapper
public interface AdminStatsMapper {

    /**
     * 统计用户总数。
     *
     * @return 数值结果
     */
    @Select("SELECT COUNT(*) FROM auth_user WHERE del_flag = 0")
    long countUsers();

    /**
     * 统计视频总数。
     *
     * @return 数值结果
     */
    @Select("SELECT COUNT(*) FROM video")
    long countVideos();

    /**
     * 统计评论总数。
     *
     * @return 数值结果
     */
    @Select("SELECT COUNT(*) FROM video_comment")
    long countComments();

    /**
     * 统计收藏夹总数。
     *
     * @return 数值结果
     */
    @Select("SELECT COUNT(*) FROM video_collection")
    long countCollections();
}
