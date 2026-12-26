package com.bilike.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.common.exception.BiLikeException;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.bilike.model.constant.RedisConstants;
import com.bilike.common.utils.PageInfo;
import com.bilike.common.utils.Result;
import com.bilike.common.utils.UserDTOHolder;
import com.bilike.model.entity.*;
import com.bilike.model.dto.AddVideoDTO;
import com.bilike.model.dto.EditVideoDTO;
import com.bilike.model.dto.VideoPageQueryDTO;
import com.bilike.model.vo.MyOperationVO;
import com.bilike.model.vo.VideoPageVO;
import com.bilike.model.vo.VideoVO;
import com.bilike.web.mapper.*;
import com.bilike.web.service.VideoCollectionsService;
import com.bilike.web.service.VideoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 视频业务服务实现。
 */
@Service
@Slf4j
public class VideoServiceImpl extends ServiceImpl<VideoMapper, Video> implements VideoService{


    /**
     * 注入的 Redis 缓存工具
     */
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    /**
     * 注入的视频数据访问
     */
    @Autowired
    private VideoMapper videoMapper;
    /**
     * 注入的用户数据访问
     */
    @Autowired
    private UserMapper userMapper;
    /**
     * 注入的视频分区数据访问
     */
    @Autowired
    private VideoSectionMapper videoSectionMapper;
    /**
     * 注入的视频状态数据访问
     */
    @Autowired
    private VideoStatusMapper videoStatusMapper;
    /**
     * 注入的视频类型数据访问
     */
    @Autowired
    private VideoTypeMapper videoTypeMapper;
    /**
     * 注入的视频标签数据访问
     */
    @Autowired
    private VideoTagsMapper videoTagsMapper;
    /**
     * 注入的视频标签Map数据访问
     */
    @Autowired
    private VideoTagMapMapper videoTagMapMapper;
    /**
     * 注入的视频收藏数数据访问
     */
    @Autowired
    private VideoCollectionsMapper videoCollectionsMapper;
    /**
     * 注入的收藏夹服务
     */
    @Autowired
    private VideoCollectionsService videoCollectionsService;

    /** 字典缓存：分区/状态/类型/标签，消除每次详情查询的 4 次全表 SQL */
    private final LoadingCache<String, Map<Integer, String>> dictCache = CacheBuilder.newBuilder()
            .maximumSize(8)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build(new CacheLoader<>() {
                @Override
                public Map<Integer, String> load(String key) {
                    Map<Integer, String> result = new HashMap<>();
                    switch (key) {
                        case "section" -> videoSectionMapper.selectList(null)
                                .forEach(s -> result.put(s.getId(), s.getName()));
                        case "status" -> videoStatusMapper.selectList(null)
                                .forEach(s -> result.put(s.getId(), s.getName()));
                        case "type" -> videoTypeMapper.selectList(null)
                                .forEach(t -> result.put(t.getId(), t.getName()));
                        case "tag" -> videoTagsMapper.selectList(null)
                                .forEach(t -> result.put(t.getId(), t.getName()));
                        default -> { }
                    }
                    return result;
                }
            });

    /** 视频详情缓存：点赞/投币/分享及视频增删改时失效 */
    private final LoadingCache<Integer, Optional<VideoVO>> detailCache = CacheBuilder.newBuilder()
            .maximumSize(2000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build(new CacheLoader<>() {
                @Override
                public Optional<VideoVO> load(Integer id) {
                    List<VideoVO> vos = toVideoVOs(Collections.singletonList(id));
                    return vos.isEmpty() ? Optional.empty() : Optional.of(vos.get(0));
                }
            });


    /**
     * 根据 ID 查询视频。
     *
     * @param id 视频的唯一标识符。
     * @return 视频对象
     */
    @Override
    public VideoVO getVideoById(Integer id) {
        return detailCache.getUnchecked(id).orElseThrow(() -> new BiLikeException("视频不存在"));
    }

    /**
     * 批量删除视频。
     *
     * @param ids 主键 ID 列表
     */
    @Override
    @Transactional
    public void deleteVideoByIds(List<Integer> ids) {
        // 1.删除关联
        for (Integer id : ids) {
            videoTagMapMapper.delete(new LambdaQueryWrapper<VideoTagMap>().eq(VideoTagMap::getVideoId, id));
        }
        // 2.删除视频
        videoMapper.deleteBatchIds(ids);
        ids.forEach(detailCache::invalidate);
    }

    /**
     * 分页查询视频。
     *
     * @param query 查询
     * @return 视频分页结果
     */
    @Override
    public PageInfo<VideoPageVO> pageVideo(VideoPageQueryDTO query) {
        // 1.构建条件
        // 1.1.分页条件
        Page<Video> page = Page.of(query.getPage(), query.getPageSize());
        // 1.2.排序条件
        // 排序方式（1最多播放 2最新发布 3最多弹幕 4最多收藏）
        if(query.getOrder() != null){
            switch (query.getOrder()){
                case 1:
                    // 按照播放量排序
                    page.addOrder(OrderItem.desc("view_count"));
                    break;
                case 2:
                    // 按照发布时间排序
                    page.addOrder(OrderItem.desc("create_time"));
                    break;
                default:
                    // 按照id排序
                    page.addOrder(OrderItem.desc("id"));
            }
        }else {
            // 默认按照id排序
            page.addOrder(OrderItem.desc("id"));
        }

        // 1.3.查询条件
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<Video>()
                .select(Video::getId, Video::getCoverImage, Video::getTitle, Video::getDuration, Video::getViewCount, Video::getUserId, Video::getCreateTime)
                .eq(Video::getStatusId, 1);
        if (query.getTitle() != null && !query.getTitle().isEmpty()) {
            wrapper.like(Video::getTitle, query.getTitle());
        }
        if (query.getSectionId() != null) {
            wrapper.eq(Video::getSectionId, query.getSectionId());
        }
        if (query.getMinDuration() != null && query.getMaxDuration() != null) {
            wrapper.ge(Video::getDuration, query.getMinDuration()).le(Video::getDuration, query.getMaxDuration());
        }

        // 2.查询
        videoMapper.selectPage(page, wrapper);
        // 3.数据非空校验
        List<Video> records = page.getRecords();
        if(records == null || records.size() == 0){
            // 无数据返回空结果
            return new PageInfo<>(Collections.emptyList(),page.getTotal());
        }
        // 4.有数据，转换
        Set<Integer> userIds = new HashSet<>();
        for (Video video : records) {
            if (video.getUserId() != null) {
                userIds.add(video.getUserId());
            }
        }
        Map<Integer, String> nickNames = new HashMap<>();
        for (User user : userIds.isEmpty() ? List.<User>of() : userMapper.selectBatchIds(userIds)) {
            nickNames.put(user.getId().intValue(), user.getNickName());
        }
        List<VideoPageVO> list = new ArrayList<>();
        for (Video video : records) {
            VideoPageVO videoPageVO = new VideoPageVO();
            BeanUtils.copyProperties(video, videoPageVO);
            videoPageVO.setUserNickName(nickNames.get(video.getUserId()));
            list.add(videoPageVO);
        }
        return new PageInfo(list, page.getTotal());
    }

    /**
     * 添加视频。
     *
     * @param addVideoDTO 新增视频请求参数
     */
    @Override
    @Transactional
    public void addVideo(AddVideoDTO addVideoDTO) {
        // 获取用户id
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 1.存入基本信息
        Video video = new Video();
        BeanUtil.copyProperties(addVideoDTO, video);
        video.setUserId(userId.intValue());
        video.setDuration(addVideoDTO.getDuration());
        video.setStatusId(0);
        video.setViewCount(0);
        video.setCreateTime(LocalDateTime.now());
        video.setUpdateTime(LocalDateTime.now());
        save(video);

        // 2.存入标签id
        for (String tag : addVideoDTO.getTags()) {
            // 2.1 插入标签
            Integer videoTagId = setVideoTag(tag);
            // 2.2 设置标签视频关联表
            VideoTagMap videoTagMap = new VideoTagMap();
            videoTagMap.setVideoId(video.getId());
            videoTagMap.setTagId(videoTagId);
            videoTagMapMapper.insert(videoTagMap);
        }
    }

    /**
     * 设置视频标签。
     *
     * @param tag 标签
     * @return 数值结果
     */
    private Integer setVideoTag(String tag){
        // 检查标签是否已经存在
        LambdaQueryWrapper<VideoTags> queryWrapper = new LambdaQueryWrapper<VideoTags>().like(VideoTags::getName, tag);
        List<Map<String, Object>> maps = videoTagsMapper.selectMaps(queryWrapper);
        if(maps.isEmpty()){
            // 新建标签
            VideoTags videoTags = new VideoTags();
            videoTags.setName(tag);
            videoTags.setCreateTime(LocalDateTime.now());
            videoTagsMapper.insert(videoTags);
            dictCache.invalidate("tag");
            return videoTags.getId();
        }
        return (Integer) maps.get(0).get("id");
    }

    /**
     * 修改视频信息。
     *
     * @param editVideoDTO 编辑视频请求参数
     */
    @Override
    @Transactional
    public void editVideo(EditVideoDTO editVideoDTO) {
        // 1.构建更新对象
        Video video = new Video();
        BeanUtil.copyProperties(editVideoDTO, video);
        videoMapper.updateById(video);
        detailCache.invalidate(video.getId());
        // 2.重新设置标签关联
        // 2.1 删除标签视频关联
        videoTagMapMapper.delete(new LambdaQueryWrapper<VideoTagMap>().eq(VideoTagMap::getVideoId, video.getId()));
        // 2.2 重新设置标签视频关联
        List<String> tags = editVideoDTO.getTags();
        for (String tag : tags) {
            // 3.1 插入标签
            Integer videoTagId = setVideoTag(tag);
            // 3.2 设置标签视频关联表
            VideoTagMap videoTagMap = new VideoTagMap();
            videoTagMap.setVideoId(video.getId());
            videoTagMap.setTagId(videoTagId);
            videoTagMapMapper.insert(videoTagMap);
        }
    }

    /**
     * 视频点赞与取消。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result likeVideo(Long videoId) {
        // 1.获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 2.判断是否已经点赞
        String key = RedisConstants.VIDEO_LIKE_KEY + videoId;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if(score == null){
            // 2.2 还未点赞，添加点赞
            boolean isSuccess = update().setSql("likes = CAST(likes AS INTEGER) + 1").eq("id", videoId).update();
            if(isSuccess){
                // 添加到redis
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
                detailCache.invalidate(videoId.intValue());
            }
        }else {
            // 2.1 已经点赞，取消点赞
            boolean isSuccess = update().setSql("likes = CAST(likes AS INTEGER) - 1").eq("id", videoId).update();
            if(isSuccess){
                // 添加到redis
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
                detailCache.invalidate(videoId.intValue());
            }
        }
        return Result.ok();
    }

    /**
     * 视频投币与取消投币。
     *
     * @param videoId 视频 ID
     * @param count 数量
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result coinVideo(Long videoId, Integer count) {
        // 1.获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 判断是否是今天前五次投币，如果是，增加10exp
        isFirstFiveCoin(userId);
        // 2.判断是否已经投币
        String key = RedisConstants.VIDEO_COIN_KEY + videoId;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if(score == null){
            boolean videoBool = update().setSql("coins = CAST(coins AS INTEGER) + " + count).eq("id", videoId).update();
            if(videoBool){
                // 添加到redis
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
                detailCache.invalidate(videoId.intValue());
            }
        }else {
            // 2.1 已经投币，返回提示信息
            return Result.failed("请勿重复投币!");
        }
        return Result.ok();
    }

    /**
     * 视频收藏与取消收藏。
     *
     * @param videoId 视频 ID
     * @param collectionIds 收藏夹
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result collectionVideo(Long videoId, List<Integer> collectionIds) {
        // 1. 获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        Integer defaultCollectionId = videoCollectionsService.ensureDefaultCollection(userId);
        List<Integer> targetIds = collectionIds == null ? List.of(defaultCollectionId) : collectionIds;
        // 2. 获取该用户所有收藏夹的id
        List<Integer> allCollectionIds = videoCollectionsMapper.getAllCollectionId(userId);

        // 3. 遍历获取所有收藏夹的id
        for (Integer collectionId : allCollectionIds) {
            String key = RedisConstants.USER_COLLECTION_KEY + userId + ":" + collectionId;
            // 4. 检查视频是否在targetIds中
            if (targetIds.contains(collectionId)) {
                // 遍历collectionIds，如果视频在其中不做任何操作，不在其中新增
                Double score = stringRedisTemplate.opsForZSet().score(key, videoId.toString());
                if (score == null) {
                    stringRedisTemplate.opsForZSet().add(key, videoId.toString(), System.currentTimeMillis());
                }
            } else {
                // 将collectionNameList以外的收藏删除
                stringRedisTemplate.opsForZSet().remove(key, videoId.toString());
            }
        }
        return Result.ok();
    }

    /**
     * 判断是否为首次投币五枚。
     *
     * @param userId 用户 ID
     * @return 统一响应结果
     */
    public Result isFirstFiveCoin(Long userId){
        // 2. 获取日期
        LocalDateTime now = LocalDateTime.now();
        // 3. 拼接key
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        String key = RedisConstants.USER_COIN_KEY + userId + keySuffix;
        // 4. 获取今天是本月的第几天
        int dayOfMonth = now.getDayOfMonth();
        // 5. 检查今天已经投币的次数
        String coinCountStr = stringRedisTemplate.opsForValue().get(key);
        Long coinCount;
        if (coinCountStr == null) {
            coinCount = 0L;
        }else {
            coinCount = Long.valueOf(coinCountStr);
        }
        // 6. 如果今天已经投币超过5次，则不增加经验值
        if (coinCount >= 5) {
            return Result.failed("今天已经投币超过5次");
        }
        // 7. 还未达到五次投币，写入Redis并增加计数器
        stringRedisTemplate.opsForValue().set(key, String.valueOf(coinCount + 1));
        return Result.ok();
    }


    /**
     * 记录视频分享行为。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result shareVideo(Long videoId) {
        // 1. 获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 判断是否是今天第一次分享，如果是，增加5exp
        isFirstShare(userId);
        // 2.判断是否已经分享过
        String key = RedisConstants.VIDEO_SHARE_KEY + videoId;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if(score == null){
            // 2.2 还未分享，添加分享数
            boolean isSuccess = update().setSql("shares = CAST(shares AS INTEGER) + 1").eq("id", videoId).update();
            if(isSuccess){
                // 添加到redis
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
                detailCache.invalidate(videoId.intValue());
            }
        }
        // 已经分享过，不增加次数
        Video video = getById(videoId);
        // 3.构造数据返回
        if(video == null){
            return Result.failed("视频不存在！");
        }
        String share = "【" + video.getTitle() + "】" + " " + video.getVideoPath();
        return Result.ok(share);
    }

    /**
     * 判断是否为首次分享视频。
     *
     * @param userId 用户 ID
     * @return 统一响应结果
     */
    public Result isFirstShare(Long userId){
        // 2.获取日期
        LocalDateTime now = LocalDateTime.now();
        // 3.拼接key
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        String key = RedisConstants.USER_SHARE_KEY + userId + keySuffix;
        // 4.获取今天是本月的第几天
        int dayOfMonth = now.getDayOfMonth();
        // 检查是否已经进行第一次分享
        boolean isSigned = stringRedisTemplate.opsForValue().getBit(key, dayOfMonth - 1);
        if (isSigned) {
            return Result.failed("不是第一次分享");
        }
        // 5.还未进行第一次分享，写入Redis
        stringRedisTemplate.opsForValue().setBit(key, dayOfMonth - 1, true);
        return Result.ok();
    }

    /**
     * 获取视频ID 列表。
     *
     * @param ids 主键 ID 列表
     * @return 统一响应结果
     */
    @Override
    public Result getVideoByIds(List<Integer> ids) {
        return Result.ok(toVideoVOs(ids));
    }

    private List<VideoVO> toVideoVOs(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<Video> videos = videoMapper.selectBatchIds(ids);
        if (videos.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Integer> authorIds = new HashSet<>();
        for (Video video : videos) {
            if (video.getUserId() != null) {
                authorIds.add(video.getUserId());
            }
        }
        Map<Integer, String> authors = new HashMap<>();
        for (User user : authorIds.isEmpty() ? List.<User>of() : userMapper.selectBatchIds(authorIds)) {
            authors.put(user.getId().intValue(), user.getNickName());
        }
        Map<Integer, String> sections = dictCache.getUnchecked("section");
        Map<Integer, String> statuses = dictCache.getUnchecked("status");
        Map<Integer, String> types = dictCache.getUnchecked("type");
        Map<Integer, String> tagNames = dictCache.getUnchecked("tag");
        Map<Integer, List<String>> tagsByVideo = new HashMap<>();
        List<VideoTagMap> tagMaps = videoTagMapMapper.selectList(
                new LambdaQueryWrapper<VideoTagMap>().in(VideoTagMap::getVideoId, ids));
        for (VideoTagMap m : tagMaps) {
            String name = tagNames.get(m.getTagId());
            if (name != null) {
                tagsByVideo.computeIfAbsent(m.getVideoId(), k -> new ArrayList<>()).add(name);
            }
        }
        List<VideoVO> result = new ArrayList<>(videos.size());
        for (Video video : videos) {
            VideoVO vo = new VideoVO();
            BeanUtils.copyProperties(video, vo);
            vo.setSection(sections.get(video.getSectionId()));
            vo.setStatus(statuses.get(video.getStatusId()));
            vo.setType(types.get(video.getType()));
            vo.setTags(tagsByVideo.getOrDefault(video.getId(), Collections.emptyList()));
            vo.setUserNickName(authors.get(video.getUserId()));
            result.add(vo);
        }
        return result;
    }


    /**
     * 查询当前用户对视频的点赞、投币与收藏状态。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    @Override
    public Result getMyOperation(Long videoId) {
        // 1.获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 2.判断是否已经点赞
        String likeKey = RedisConstants.VIDEO_LIKE_KEY + videoId;
        Double likeScore = stringRedisTemplate.opsForZSet().score(likeKey, userId.toString());
        // 3.判断是否已经投币
        String coinKey = RedisConstants.VIDEO_COIN_KEY + videoId;
        Double coinScore = stringRedisTemplate.opsForZSet().score(coinKey, userId.toString());
        // 3.是否收藏
        // 3.1. 获取该用户所有收藏夹的id
        List<Integer> allCollectionIds = videoCollectionsMapper.getAllCollectionId(userId);
        // 3.2 遍历获取所有收藏夹的id
        Double collectScore = null;
        for (Integer collectionId : allCollectionIds) {
            String collectKey = RedisConstants.USER_COLLECTION_KEY + userId + ":" + collectionId;
            collectScore = stringRedisTemplate.opsForZSet().score(collectKey, videoId.toString());
            if(collectScore != null){
                 break;
            }
        }
        // 3.3 返回数据
        MyOperationVO operation = new MyOperationVO(likeScore != null, coinScore != null, collectScore != null);
        return Result.ok(operation);
    }

    /**
     * 判断用户是否首次观看该视频。
     *
     * @return 是否首次观看
     */
    @Override
    public Result isFirstVideoView() {
        // 1.获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 2.获取日期
        LocalDateTime now = LocalDateTime.now();
        // 3.拼接key
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        String key = RedisConstants.USER_VIDEO_KEY + userId + keySuffix;
        // 4.获取今天是本月的第几天
        int dayOfMonth = now.getDayOfMonth();
        // 检查是否已经进行第一次看视频
        boolean isSigned = stringRedisTemplate.opsForValue().getBit(key, dayOfMonth - 1);
        if (isSigned) {
            return Result.failed("不是第一次看视频");
        }
        // 5.还未进行第一次分享，写入Redis
        stringRedisTemplate.opsForValue().setBit(key, dayOfMonth - 1, true);
        return Result.ok();
    }
}

