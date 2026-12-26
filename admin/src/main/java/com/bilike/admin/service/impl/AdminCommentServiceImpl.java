package com.bilike.admin.service.impl;

import com.bilike.admin.mapper.AdminManageMapper;
import com.bilike.admin.service.AdminCommentService;
import com.bilike.admin.vo.AdminCommentVO;
import com.bilike.common.exception.BiLikeException;
import com.bilike.model.vo.PageResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 管理端评论治理服务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminCommentServiceImpl implements AdminCommentService {

    /**
     * 管理端数据访问接口
     */
    private final AdminManageMapper adminManageMapper;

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
    @Override
    public PageResultVO<AdminCommentVO> pageComments(Integer delFlag, Integer videoId, String keyword, Integer pageNo, Integer pageSize) {
        int page = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int size = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        List<AdminCommentVO> items = adminManageMapper.selectComments(delFlag, videoId, kw, size, (page - 1) * size);
        long counts = adminManageMapper.countComments(delFlag, videoId, kw);
        return new PageResultVO<>(items, counts, page, size);
    }

    /**
     * 删除评论（软删）。
     *
     * @param id 评论主键
     */
    @Override
    @Transactional
    public void deleteComment(Integer id) {
        updateFlag(id, 1);
    }

    /**
     * 恢复评论。
     *
     * @param id 评论主键
     */
    @Override
    @Transactional
    public void restoreComment(Integer id) {
        updateFlag(id, 0);
    }

    /**
     * 更新评论删除标志。
     *
     * @param id 评论主键
     * @param flag 删除标志
     */
    private void updateFlag(Integer id, int flag) {
        if (id == null || id < 1) {
            throw new BiLikeException("评论编号不合法");
        }
        if (adminManageMapper.updateCommentFlag(id, flag) == 0) {
            throw new BiLikeException("评论不存在");
        }
    }
}
