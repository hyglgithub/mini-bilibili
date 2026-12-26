package com.bilike.admin.vo;

import lombok.Data;

/**
 * 管理端视频列表展示对象。
 */
@Data
public class AdminVideoVO {

    /**
     * 视频主键
     */
    private Integer id;

    /**
     * 视频标题
     */
    private String title;

    /**
     * 视频封面
     */
    private String coverImage;

    /**
     * 视频状态：0待审核/下架、1已发布、2限流、3已删除
     */
    private Integer statusId;

    /**
     * 分区名称
     */
    private String sectionName;

    /**
     * 视频类型名称
     */
    private String typeName;

    /**
     * UP 主昵称
     */
    private String userNickName;

    /**
     * 播放量
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private String likes;

    /**
     * 投币数
     */
    private String coins;

    /**
     * 收藏数
     */
    private String collections;

    /**
     * 分享数
     */
    private String shares;

    /**
     * 创建时间
     */
    private String createTime;
}
