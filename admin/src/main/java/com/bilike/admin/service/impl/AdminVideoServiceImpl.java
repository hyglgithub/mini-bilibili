package com.bilike.admin.service.impl;

import com.bilike.admin.mapper.AdminManageMapper;
import com.bilike.admin.service.AdminVideoService;
import com.bilike.admin.vo.AdminVideoVO;
import com.bilike.common.exception.BiLikeException;
import com.bilike.model.vo.PageResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 管理端视频审核服务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminVideoServiceImpl implements AdminVideoService {

    /**
     * 管理端数据访问接口
     */
    private final AdminManageMapper adminManageMapper;

    /**
     * 分页查询视频列表。
     *
     * @param statusId 视频状态，null 表示全部
     * @param keyword 标题关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public PageResultVO<AdminVideoVO> pageVideos(Integer statusId, String keyword, Integer pageNo, Integer pageSize) {
        int page = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int size = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        List<AdminVideoVO> items = adminManageMapper.selectVideos(statusId, kw, size, (page - 1) * size);
        long counts = adminManageMapper.countVideos(statusId, kw);
        return new PageResultVO<>(items, counts, page, size);
    }

    /**
     * 更新视频审核状态。
     *
     * @param id 视频主键
     * @param statusId 目标状态
     */
    @Override
    @Transactional
    public void updateStatus(Integer id, Integer statusId) {
        if (id == null || id < 1 || statusId == null || !Set.of(0, 1, 2, 3).contains(statusId)) {
            throw new BiLikeException("视频编号或状态不合法");
        }
        if (adminManageMapper.updateVideoStatus(id, statusId) == 0) {
            throw new BiLikeException("视频不存在");
        }
    }
}
