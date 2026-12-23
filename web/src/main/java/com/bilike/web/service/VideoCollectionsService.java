package com.bilike.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.common.utils.Result;
import com.bilike.model.entity.VideoCollections;
import com.bilike.model.vo.CollectionVO;

/**
 * 视频收藏夹表 服务类。
 */
public interface VideoCollectionsService extends IService<VideoCollections> {

    /**
     * 新增视频收藏夹。
     *
     * @param collectionDTO 收藏夹
     * @return 统一响应结果
     */
    Result addCollection(VideoCollections collectionDTO);

    /**
     * 根据收藏夹 ID 查询收藏夹详情。
     *
     * @param collectionId 收藏夹 ID
     * @return 收藏夹对象
     */
    CollectionVO getCollectionById(Integer collectionId);

    /**
     * 查询当前用户的全部收藏夹。
     *
     * @return 统一响应结果
     */
    Result getCollectionList();

    /**
     * 删除指定收藏夹。
     *
     * @param collectionId 收藏夹 ID
     * @return 统一响应结果
     */
    Result deleteCollection(Integer collectionId);

    /**
     * 修改收藏夹信息。
     *
     * @param videoCollections 视频
     * @return 统一响应结果
     */
    Result updateCollection(VideoCollections videoCollections);

    /**
     * 确保用户拥有默认收藏夹，返回其 ID。
     *
     * @param userId 用户 ID
     * @return 默认收藏夹 ID
     */
    Integer ensureDefaultCollection(Long userId);

    /**
     * 查询当前用户收藏的所有视频 ID。
     *
     * @return 统一响应结果
     */
    Result getCollectedVideoIds();
}
