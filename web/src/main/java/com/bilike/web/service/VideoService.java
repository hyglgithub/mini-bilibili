package com.bilike.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.common.utils.PageInfo;
import com.bilike.common.utils.Result;
import com.bilike.model.dto.AddVideoDTO;
import com.bilike.model.dto.EditVideoDTO;
import com.bilike.model.dto.VideoPageQueryDTO;
import com.bilike.model.entity.Video;
import com.bilike.model.vo.VideoPageVO;
import com.bilike.model.vo.VideoVO;

import java.util.List;

/**
 * 视频业务服务接口。
 */
public interface VideoService extends IService<Video> {

    /**
     * 根据 ID 查询视频。
     *
     * @param id 主键 ID
     * @return 视频对象
     */
    VideoVO getVideoById(Integer id);

    /**
     * 批量删除视频。
     *
     * @param ids 主键 ID 列表
     */
    void deleteVideoByIds(List<Integer> ids);

    /**
     * 分页查询视频。
     *
     * @param pageQueryDTO 视频分页查询条件
     * @return 视频分页结果
     */
    PageInfo<VideoPageVO> pageVideo(VideoPageQueryDTO pageQueryDTO);

    /**
     * 添加视频。
     *
     * @param addVideoDTO 新增视频请求参数
     */
    void addVideo(AddVideoDTO addVideoDTO);

    /**
     * 修改视频信息。
     *
     * @param editVideoDTO 编辑视频请求参数
     */
    void editVideo(EditVideoDTO editVideoDTO);

    /**
     * 视频点赞与取消。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    Result likeVideo(Long videoId);

    /**
     * 视频投币与取消投币。
     *
     * @param videoId 视频 ID
     * @param count 数量
     * @return 统一响应结果
     */
    Result coinVideo(Long videoId, Integer count);

    /**
     * 视频收藏与取消收藏。
     *
     * @param videoId 视频 ID
     * @param collectionIds 收藏夹
     * @return 统一响应结果
     */
    Result collectionVideo(Long videoId, List<Integer> collectionIds);

    /**
     * 记录视频分享行为。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    Result shareVideo(Long videoId);

    /**
     * 获取视频ID 列表。
     *
     * @param ids 主键 ID 列表
     * @return 统一响应结果
     */
    Result getVideoByIds(List<Integer> ids);

    /**
     * 查询当前用户对视频的点赞、投币与收藏状态。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    Result getMyOperation(Long videoId);

    /**
     * 判断用户是否首次观看该视频。
     *
     * @return 是否首次观看
     */
    Result isFirstVideoView();
}
