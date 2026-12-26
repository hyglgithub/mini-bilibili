package com.bilike.admin.service;

import com.bilike.admin.vo.AdminCommentVO;
import com.bilike.model.vo.PageResultVO;

/**
 * 管理端评论治理服务接口。
 */
public interface AdminCommentService {

    /**
     * 分页查询评论列表。
     *
     * @param delFlag 删除标志，null 表示全部
     * @param videoId 视频主键
     * @param keyword 内容关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResultVO<AdminCommentVO> pageComments(Integer delFlag, Integer videoId, String keyword, Integer pageNo, Integer pageSize);

    /**
     * 删除评论（软删）。
     *
     * @param id 评论主键
     */
    void deleteComment(Integer id);

    /**
     * 恢复评论。
     *
     * @param id 评论主键
     */
    void restoreComment(Integer id);
}
