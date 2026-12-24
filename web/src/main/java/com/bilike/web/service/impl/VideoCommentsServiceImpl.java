package com.bilike.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.common.utils.PageInfo;
import com.bilike.common.utils.Result;
import com.bilike.common.utils.UserDTOHolder;
import com.bilike.model.constant.RedisConstants;
import com.bilike.model.entity.VideoComments;
import com.bilike.model.vo.VideoCommentVO;
import com.bilike.web.mapper.VideoCommentsMapper;
import com.bilike.web.service.UserService;
import com.bilike.web.service.VideoCommentsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 视频评论服务实现，支持任意层级回复。
 */
@Service
public class VideoCommentsServiceImpl extends ServiceImpl<VideoCommentsMapper, VideoComments> implements VideoCommentsService {

    @Autowired
    private UserService userService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result pageComment(Integer videoId, Integer pageNum, Integer pageSize, Integer order) {
        Page<VideoComments> page = new Page(pageNum, pageSize);
        page.addOrder(order != null && order == 2
                ? OrderItem.desc("create_time") : OrderItem.desc("likes"));
        LambdaQueryWrapper<VideoComments> rootQuery = new LambdaQueryWrapper<VideoComments>()
                .eq(VideoComments::getVideoId, videoId)
                .eq(VideoComments::getParentId, 0)
                .eq(VideoComments::getDelFlag, 0);
        page(page, rootQuery);
        List<VideoComments> roots = page.getRecords();
        if (roots == null || roots.isEmpty()) {
            return Result.ok(new PageInfo<VideoCommentVO>(Collections.emptyList(), 0L));
        }

        List<VideoComments> all = list(new LambdaQueryWrapper<VideoComments>()
                .eq(VideoComments::getVideoId, videoId)
                .eq(VideoComments::getDelFlag, 0));
        Map<Integer, String> nickNames = new HashMap<>();
        Set<Integer> userIds = all.stream()
                .map(VideoComments::getReplyUserId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        all.forEach(c -> userIds.add(c.getUserId()));
        for (com.bilike.model.entity.User user : userService.listByIds(userIds)) {
            nickNames.put(user.getId().intValue(), user.getNickName());
        }

        List<VideoCommentVO> allVos = BeanUtil.copyToList(all, VideoCommentVO.class);
        Map<Integer, VideoCommentVO> byId = new HashMap<>();
        Map<Integer, List<VideoCommentVO>> childrenByParent = new HashMap<>();
        for (VideoCommentVO vo : allVos) {
            vo.setUserName(nickNames.get(vo.getUserId()));
            vo.setReplyUserName(nickNames.get(vo.getReplyUserId()));
            vo.setChildren(Collections.emptyList());
            childrenByParent.computeIfAbsent(vo.getParentId() == null ? 0 : vo.getParentId(),
                    k -> new ArrayList<>()).add(vo);
            byId.put(vo.getId(), vo);
        }
        Comparator<VideoCommentVO> byTime = Comparator.comparing(
                VideoCommentVO::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()));
        childrenByParent.values().forEach(list -> list.sort(byTime));

        // 评论按两层展示：一级评论下平铺全部后代回复，用 replyUserName 标明回复对象
        List<VideoCommentVO> result = roots.stream()
                .map(root -> byId.get(root.getId()))
                .map(root -> {
                    List<VideoCommentVO> replies = new ArrayList<>();
                    Deque<Integer> queue = new ArrayDeque<>();
                    queue.add(root.getId());
                    while (!queue.isEmpty()) {
                        for (VideoCommentVO child : childrenByParent.getOrDefault(queue.poll(), Collections.emptyList())) {
                            replies.add(child);
                            queue.add(child.getId());
                        }
                    }
                    replies.sort(byTime);
                    root.setChildren(replies);
                    return root;
                })
                .toList();
        return Result.ok(new PageInfo<VideoCommentVO>(result, page.getTotal()));
    }

    @Override
    @Transactional
    public Result addComment(VideoComments comments) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        LocalDateTime now = LocalDateTime.now();
        Integer parentId = comments.getParentId() == null ? 0 : comments.getParentId();
        comments.setUserId(userId.intValue());
        comments.setParentId(parentId);
        comments.setLikes(0);
        comments.setDelFlag(0);
        comments.setCreateTime(now);
        comments.setUpdateTime(now);
        if (parentId > 0) {
            VideoComments parent = getById(parentId);
            if (parent == null || !Integer.valueOf(0).equals(parent.getDelFlag())
                    || !parent.getVideoId().equals(comments.getVideoId())) {
                return Result.failed("回复的评论不存在");
            }
            comments.setReplyUserId(parent.getUserId());
            comments.setReplyCommentId(parentId);
        } else {
            comments.setReplyUserId(0);
            comments.setReplyCommentId(0);
        }
        return save(comments) ? Result.ok() : Result.failed();
    }

    @Override
    @Transactional
    public Result deleteComment(List<Integer> commentIds) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        List<VideoComments> targets = listByIds(commentIds);
        if (targets.size() != commentIds.size()
                || targets.stream().anyMatch(c -> !userId.equals(c.getUserId().longValue()))) {
            return Result.failed("只能删除自己的评论");
        }
        Set<Integer> videoIds = targets.stream().map(VideoComments::getVideoId).collect(Collectors.toSet());
        List<VideoComments> all = list(new LambdaQueryWrapper<VideoComments>()
                .in(VideoComments::getVideoId, videoIds)
                .eq(VideoComments::getDelFlag, 0));
        Map<Integer, List<Integer>> childrenByParent = new HashMap<>();
        for (VideoComments c : all) {
            childrenByParent.computeIfAbsent(c.getParentId() == null ? 0 : c.getParentId(),
                    k -> new ArrayList<>()).add(c.getId());
        }
        Set<Integer> toDelete = new HashSet<>(commentIds);
        Deque<Integer> queue = new ArrayDeque<>(commentIds);
        while (!queue.isEmpty()) {
            for (Integer childId : childrenByParent.getOrDefault(queue.poll(), Collections.emptyList())) {
                if (toDelete.add(childId)) {
                    queue.add(childId);
                }
            }
        }
        update().setSql("del_flag = 1").in("id", toDelete).update();
        return Result.ok();
    }

    @Override
    @Transactional
    public Result likeComment(Integer commentId) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        String key = RedisConstants.COLLECTION_LIKE_KEY + commentId;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if (score == null) {
            boolean isSuccess = update().setSql("likes = likes + 1").eq("id", commentId).update();
            if (isSuccess) {
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        } else {
            boolean isSuccess = update().setSql("likes = likes - 1").eq("id", commentId).update();
            if (isSuccess) {
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
        return Result.ok();
    }
}
