package com.bilike.admin.service;

import com.bilike.admin.vo.AdminVideoVO;
import com.bilike.model.vo.PageResultVO;

/**
 * 管理端视频审核服务接口。
 */
public interface AdminVideoService {

    /**
     * 分页查询视频列表。
     *
     * @param statusId 视频状态，null 表示全部
     * @param keyword 标题关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResultVO<AdminVideoVO> pageVideos(Integer statusId, String keyword, Integer pageNo, Integer pageSize);

    /**
     * 更新视频审核状态。
     *
     * @param id 视频主键
     * @param statusId 目标状态
     */
    void updateStatus(Integer id, Integer statusId);
}
