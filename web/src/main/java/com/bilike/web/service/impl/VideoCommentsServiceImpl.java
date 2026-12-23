package com.bilike.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.constant.RedisConstants;
import com.bilike.common.utils.PageInfo;
import com.bilike.common.utils.Result;
import com.bilike.common.utils.UserDTOHolder;
import com.bilike.model.entity.VideoComments;
import com.bilike.model.vo.VideoCommentVO;
import com.bilike.web.mapper.VideoCommentsMapper;
import com.bilike.web.service.VideoCommentsService;
import com.bilike.web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 视频评论表 服务实现类。
 */
@Service
public class VideoCommentsServiceImpl extends ServiceImpl<VideoCommentsMapper, VideoComments> implements VideoCommentsService {

    /**
     * 用户服务
     */
    @Autowired
    private UserService userService;
    /**
     * 注入的stringRedis模板
     */
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 分页查询视频评论。
     *
     * @param videoId 视频 ID
     * @param pageNum 分页
     * @param pageSize 分页
     * @param order order 参数
     * @return 统一响应结果
     */
    @Override
    public Result pageComment(Integer videoId, Integer pageNum, Integer pageSize, Integer order) {
        // 1.构建查询条件
        // 1.1 分页参数
        Page<VideoComments> page = new Page(pageNum, pageSize);
        // 1.2 排序条件
        if(order != null){
            switch (order){
                case 1:
                    // 按最热排序
                    page.addOrder(OrderItem.desc("likes"));
                    break;
                case 2:
                    // 按最新排序
                    page.addOrder(OrderItem.desc("create_time"));
                    break;
                default:
                    // 按最热排序
                    page.addOrder(OrderItem.desc("likes"));
                    break;
            }
        }else{
            // 按最热排序
            page.addOrder(OrderItem.desc("likes"));
        }
        // 1.3 查询条件: 获取该视频的顶级评论
        LambdaQueryWrapper<VideoComments> queryWrapper = new LambdaQueryWrapper<VideoComments>()
                .eq(VideoComments::getVideoId, videoId)
                .eq(VideoComments::getParentId, 0)
                .eq(VideoComments::getDelFlag, 0);

        // 2.查询数据库
        page(page, queryWrapper);

        // 3.数据非空校验
        List<VideoComments> records = page.getRecords();
        if(records == null || records.size() == 0){
            // 3.1 无数据，返回空分页对象（避免 null 响应体）
            return Result.ok(new PageInfo<VideoCommentVO>(Collections.emptyList(), 0L));
        }
        // 3.2 有数据，进行数据转换
        List<VideoCommentVO> commentVOList = toVideoCommentVO(records);
        // 3.3 查询所有根评论对应的子评论集合，并且赋值给对应的属性
        for (VideoCommentVO commentVO : commentVOList) {
            List<VideoCommentVO> childrenComment = getChildrenComment(commentVO.getId());
            commentVO.setChildren(childrenComment);
        }

        // 4.查询评论总数
        long count = count(new LambdaQueryWrapper<VideoComments>().eq(VideoComments::getVideoId, videoId).eq(VideoComments::getDelFlag, 0));
        return Result.ok(new PageInfo<VideoCommentVO>(commentVOList, count));
    }

    /**
     * 查询评论的子回复列表。
     *
     * @param commentId 评论 ID
     * @return 视频列表
     */
    private List<VideoCommentVO> getChildrenComment(Integer commentId){
        // 1.构建查询条件
        LambdaQueryWrapper<VideoComments> queryWrapper = new LambdaQueryWrapper<VideoComments>()
                .eq(VideoComments::getParentId, commentId)
                .eq(VideoComments::getDelFlag, 0)
                .orderByDesc(VideoComments::getCreateTime);
        // 2.查询
        List<VideoComments> list = list(queryWrapper);
        // 3.非空校验
        if(list == null || list.size() == 0){
            return Collections.emptyList();
        }
        // 4.类型转换
        List<VideoCommentVO> videoCommentVOS = toVideoCommentVO(list);
        return videoCommentVOS;
    }

    /**
     * 视频评论视图对象。
     *
     * @param list 列表
     * @return 视频列表
     */
    private List<VideoCommentVO> toVideoCommentVO(List<VideoComments> list){
        List<VideoCommentVO> commentVOS = BeanUtil.copyToList(list, VideoCommentVO.class);
        for (VideoCommentVO commentVO : commentVOS) {
            // 子评论额外的处理
            if(commentVO.getParentId() != 0){
                String replyUserName = userService.getById(commentVO.getReplyUserId()).getNickName();
                commentVO.setReplyUserName(replyUserName);
            }
        }
        return commentVOS;
    }


    /**
     * 发表视频评论或回复。
     *
     * @param comments 评论
     * @return 统一响应结果
     */
    @Override
    public Result addComment(VideoComments comments) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        LocalDateTime now = LocalDateTime.now();
        comments.setUserId(userId.intValue());
        comments.setParentId(0);
        comments.setLikes(0);
        comments.setDelFlag(0);
        comments.setCreateTime(now);
        comments.setUpdateTime(now);
        return save(comments) ? Result.ok() : Result.failed();
    }

    /**
     * 删除指定视频评论。
     *
     * @param commentIds 评论
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result deleteComment(List<Integer> commentIds) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        List<VideoComments> videoComments = listByIds(commentIds);
        if (videoComments.size() != commentIds.size()
                || videoComments.stream().anyMatch(c -> !userId.equals(c.getUserId().longValue()))) {
            return Result.failed("只能删除自己的评论");
        }
        for (VideoComments videoComment : videoComments) {
            // 删除该评论
            update().setSql("del_flag = 1").eq("id", videoComment.getId()).update();
            if (videoComment.getParentId() == 0) {
                // 如果是父评论，删除旗下的子评论
                update().setSql("del_flag = 1").eq("parent_id", videoComment.getId()).update();
            }
        }
        return Result.ok();
    }


    /**
     * 评论点赞与取消点赞。
     *
     * @param commentId 评论 ID
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result likeComment(Integer commentId) {
        // 1.获取用户信息
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 2.判断是否已经点赞
        String key = RedisConstants.COLLECTION_LIKE_KEY + commentId;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if(score == null){
            // 2.2 还未点赞，添加点赞
            boolean isSuccess = update().setSql("likes = likes + 1").eq("id", commentId).update();
            if(isSuccess){
                // 添加到redis
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        }else {
            // 2.1 已经点赞，取消点赞
            boolean isSuccess = update().setSql("likes = likes - 1").eq("id", commentId).update();
            if(isSuccess){
                // 添加到redis
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
        return Result.ok();
    }
}


