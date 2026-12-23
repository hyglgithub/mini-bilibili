package com.bilike.web.controller;

import com.bilike.common.utils.PageInfo;
import com.bilike.common.utils.Result;
import com.bilike.model.dto.AddVideoDTO;
import com.bilike.model.dto.EditVideoDTO;
import com.bilike.model.dto.VideoPageQueryDTO;
import com.bilike.model.vo.VideoPageVO;
import com.bilike.model.vo.VideoVO;
import com.bilike.web.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频增删改查与互动接口控制器。
 */
@Slf4j
@RestController
@Validated
@Tag(name="视频相关接口")
@RequestMapping("/api/videos")
public class VideoController {

    /**
     * 视频服务
     */
    @Autowired
    private VideoService videoService;

    /**
     * 添加视频。
     *
     * @param addVideoDTO 新增视频请求参数
     * @return 统一响应结果
     */
    @PostMapping("/add")
    @Operation(summary = "添加视频")
    public Result addVideo(@Valid @RequestBody AddVideoDTO addVideoDTO){
        log.info("添加视频:{}",addVideoDTO);
        videoService.addVideo(addVideoDTO);
        return Result.ok();
    }

    /**
     * 根据id查询视频。
     *
     * @param id 主键 ID
     * @return 统一响应结果
     */
    @Operation(summary = "根据id查询视频")
    @GetMapping("/{id}")
    public Result getVideoById(@PathVariable Integer id){
        log.info("根据id查询视频:{}",id);
        VideoVO videoVO = videoService.getVideoById(id);
        return Result.ok(videoVO);
    }


    /**
     * 批量删除视频。
     *
     * @param ids 主键 ID 列表
     * @return 统一响应结果
     */
    @Operation(summary = "批量删除视频")
    @DeleteMapping("/{ids}")
    public Result deleteVideoByIds(@PathVariable List<Integer> ids){
        log.info("批量删除视频:{}",ids);
        videoService.deleteVideoByIds(ids);
        return Result.ok();
    }

    /**
     * 批量查询视频。
     *
     * @param ids 主键 ID 列表
     * @return 统一响应结果
     */
    @Operation(summary = "批量查询视频")
    @GetMapping("/batch/{ids}")
    public Result getVideoByIds(@PathVariable List<Integer> ids){
        return videoService.getVideoByIds(ids);
    }


    /**
     * 分页查询视频。
     *
     * @param pageNo 分页
     * @param pageSize 分页
     * @param title title 参数
     * @param order order 参数
     * @param sectionId sectionId 参数
     * @param minDuration minDuration 参数
     * @param maxDuration maxDuration 参数
     * @return 统一响应结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询视频")
    public Result pageVideo(@RequestParam(defaultValue = "1") Integer pageNo,
                            @RequestParam(defaultValue = "10") Integer pageSize,
                            @RequestParam(required = false) String title,
                            @RequestParam(required = false) Integer order,
                            @RequestParam(required = false) Integer sectionId,
                            @RequestParam(required = false) Integer minDuration,
                            @RequestParam(required = false) Integer maxDuration) {
        VideoPageQueryDTO query = new VideoPageQueryDTO();
        query.setPage(pageNo);
        query.setPageSize(pageSize);
        query.setTitle(title);
        query.setOrder(order);
        query.setSectionId(sectionId);
        query.setMinDuration(minDuration);
        query.setMaxDuration(maxDuration);
        log.info("分页查询视频:{}", query);
        return Result.ok(videoService.pageVideo(query));
    }

    /**
     * 修改视频信息。
     *
     * @param editVideoDTO 编辑视频请求参数
     * @return 统一响应结果
     */
    @PutMapping("/edit")
    @Operation(summary = "修改视频信息")
    public Result editVideo(@Valid @RequestBody EditVideoDTO editVideoDTO){
        log.info("修改视频信息：{}",editVideoDTO);
        videoService.editVideo(editVideoDTO);
        return Result.ok();
    }

    /**
     * 视频点赞与取消。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    @PutMapping("/like/{videoId}")
    @Operation(summary = "视频点赞与取消")
    public Result likeVideo(@PathVariable Long videoId){
        return videoService.likeVideo(videoId);
    }

    /**
     * 视频投币。
     *
     * @param videoId 视频 ID
     * @param count 数量
     * @return 统一响应结果
     */
    @PutMapping("/coin/{videoId}")
    @Operation(summary = "视频投币")
    public Result coinVideo(@PathVariable long videoId, @RequestParam Integer count){
        return videoService.coinVideo(videoId, count);
    }

    /**
     * 视频收藏与取消。
     *
     * @param videoId 视频 ID
     * @param collectionIds 收藏夹
     * @return 统一响应结果
     */
    @PostMapping("/collection/{videoId}")
    @Operation(summary = "视频收藏与取消")
    public Result collectionVideo(@PathVariable Long videoId, @RequestParam(required = false) List<Integer> collectionIds){
        log.info("视频收藏与取消:{},{}",videoId,collectionIds);
        return videoService.collectionVideo(videoId, collectionIds);
    }

    /**
     * 视频分享。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    @GetMapping("/share/{videoId}")
    @Operation(summary = "视频分享")
    public Result shareVideo(@PathVariable Long videoId){
        return videoService.shareVideo(videoId);
    }

    /**
     * 查询是否点赞投币收藏。
     *
     * @param videoId 视频 ID
     * @return 统一响应结果
     */
    @Operation(summary = "查询是否点赞投币收藏")
    @GetMapping("/operation/{videoId}")
    public Result getMyOperation(@PathVariable Long videoId){
        return videoService.getMyOperation(videoId);
    }

    /**
     * 查询是否是今天第一次观看视频。
     *
     * @return 是否首次观看
     */
    @Operation(summary = "查询是否是今天第一次观看视频")
    @GetMapping("/first-view")
    public Result isFirstVideoView(){
        return videoService.isFirstVideoView();
    }
}
