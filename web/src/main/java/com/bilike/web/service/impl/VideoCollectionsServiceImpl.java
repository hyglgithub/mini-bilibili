package com.bilike.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.common.exception.BiLikeException;
import com.bilike.model.constant.RedisConstants;
import com.bilike.common.utils.Result;
import com.bilike.common.utils.UserDTOHolder;
import com.bilike.model.constant.RedisConstants;
import com.bilike.model.entity.VideoCollections;
import com.bilike.model.vo.CollectionVO;
import com.bilike.web.mapper.VideoCollectionsMapper;
import com.bilike.web.service.VideoCollectionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 视频收藏夹表 服务实现类。
 */
@Service
public class VideoCollectionsServiceImpl extends ServiceImpl<VideoCollectionsMapper, VideoCollections> implements VideoCollectionsService {

    /**
     * 注入的 Redis 缓存工具
     */
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    /**
     * 注入的收藏数数据访问
     */
    @Autowired
    private VideoCollectionsMapper collectionsMapper;

    /**
     * 新增视频收藏夹。
     *
     * @param collectionDTO 收藏夹
     * @return 统一响应结果
     */
    @Override
    public Result addCollection(VideoCollections collectionDTO) {
        // 获取登录用户
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 构建插入对象
        VideoCollections videoCollections = new VideoCollections();
        BeanUtil.copyProperties(collectionDTO, videoCollections);
        videoCollections.setUserId(userId);
        save(videoCollections);
        return Result.ok();
    }

    /**
     * 根据收藏夹 ID 查询收藏夹详情。
     *
     * @param collectionId 收藏夹 ID
     * @return 收藏夹对象
     */
    @Override
    public CollectionVO getCollectionById(Integer collectionId) {
        // 获取收藏夹的基本信息
        VideoCollections videoCollections = getById(collectionId);
        if(videoCollections == null){
            throw new BiLikeException("收藏夹不存在");
        }
        // 获取收藏夹中的所有视频ID
        String key = RedisConstants.USER_COLLECTION_KEY + videoCollections.getUserId() + ":" + collectionId;
        Set<String> range = stringRedisTemplate.opsForZSet().range(key, 0, -1);
        // 构建对象返回前端
        CollectionVO collectionVO = new CollectionVO();
        collectionVO.setVideoCollections(videoCollections);
        collectionVO.setVideoList(range);
        return collectionVO;
    }


    /**
     * 查询当前用户的全部收藏夹。
     *
     * @return 统一响应结果
     */
    @Override
    public Result getCollectionList() {
        Long userId = UserDTOHolder.getUserDTO().getId();
        List<VideoCollections> collections = collectionsMapper.getCollectionList(userId);
        return Result.ok(collections);
    }

    /**
     * 删除指定收藏夹。
     *
     * @param collectionId 收藏夹 ID
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result deleteCollection(Integer collectionId) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 数据库中删除（PostgreSQL）
        Boolean isSuccess = collectionsMapper.deleteCollection(collectionId, userId);
        // redis中删除
        if(isSuccess){
            String key = RedisConstants.USER_COLLECTION_KEY +  userId + ":" + collectionId;
            stringRedisTemplate.delete(key);
        }
        return Result.ok();
    }

    /**
     * 修改收藏夹信息。
     *
     * @param videoCollections 视频
     * @return 统一响应结果
     */
    @Override
    public Result updateCollection(VideoCollections videoCollections) {
        boolean isSuccess = updateById(videoCollections);
        if(!isSuccess){
            return Result.failed();
        }
        return Result.ok();
    }

    @Override
    @Transactional
    public Integer ensureDefaultCollection(Long userId) {
        List<Integer> ids = collectionsMapper.getAllCollectionId(userId);
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        LocalDateTime now = LocalDateTime.now();
        VideoCollections folder = new VideoCollections()
                .setUserId(userId)
                .setName("默认收藏夹")
                .setCreatedTime(now)
                .setUpdatedTime(now);
        save(folder);
        return folder.getId().intValue();
    }

    @Override
    public Result getCollectedVideoIds() {
        Long userId = UserDTOHolder.getUserDTO().getId();
        Set<Integer> videoIds = new java.util.HashSet<>();
        for (Integer collectionId : collectionsMapper.getAllCollectionId(userId)) {
            Set<String> members = stringRedisTemplate.opsForZSet()
                    .range(RedisConstants.USER_COLLECTION_KEY + userId + ":" + collectionId, 0, -1);
            if (members == null) {
                continue;
            }
            for (String member : members) {
                try {
                    videoIds.add(Integer.valueOf(member));
                } catch (NumberFormatException ignored) {
                    // 忽略非数字视频 ID
                }
            }
        }
        return Result.ok(videoIds.stream().sorted().toList());
    }
}
