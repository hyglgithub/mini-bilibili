package com.bilike.admin.vo;

import lombok.Data;

/**
 * 管理端评论列表展示对象。
 */
@Data
public class AdminCommentVO {

    /**
     * 评论主键
     */
    private Integer id;

    /**
     * 所属视频主键
     */
    private Integer videoId;

    /**
     * 所属视频标题
     */
    private String videoTitle;

    /**
     * 评论用户主键
     */
    private Integer userId;

    /**
     * 评论用户昵称
     */
    private String userNickName;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 点赞数
     */
    private Integer likes;

    /**
     * 删除标志：0正常、1已删除
     */
    private Integer delFlag;

    /**
     * 创建时间
     */
    private String createTime;
}
