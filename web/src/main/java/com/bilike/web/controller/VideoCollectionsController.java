package com.bilike.web.controller;


import com.bilike.common.utils.Result;
import com.bilike.model.validation.ValidGroup;
import com.bilike.model.entity.VideoCollections;
import com.bilike.model.vo.CollectionVO;
import com.bilike.web.service.VideoCollectionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 视频收藏夹表 前端控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/collections")
@Tag(name = "视频收藏模块")
public class VideoCollectionsController {

    /**
     * 收藏数服务
     */
    @Autowired
    private VideoCollectionsService collectionsService;

    /**
     * 添加收藏夹。
     *
     * @param collectionDTO 收藏夹
     * @return 统一响应结果
     */
    @Operation(summary = "添加收藏夹")
    @PostMapping
    public Result addCollection(@Validated(value = ValidGroup.Create.class)
                                    @RequestBody VideoCollections collectionDTO){
        log.info("添加收藏夹:{}",collectionDTO );
        return collectionsService.addCollection(collectionDTO);
    }

    /**
     * 根据id查询收藏夹。
     *
     * @param collectionId 收藏夹 ID
     * @return 统一响应结果
     */
    @Operation(summary = "根据id查询收藏夹")
    @GetMapping("/{collectionId}")
    public Result getCollectionById(@PathVariable Integer collectionId){
        CollectionVO collectionVO = collectionsService.getCollectionById(collectionId);
        return Result.ok(collectionVO);
    }

    /**
     * 获取用户所有收藏夹。
     *
     * @return 统一响应结果
     */
    @Operation(summary = "获取用户所有收藏夹")
    @GetMapping("/list")
    public Result getCollectionList(){
        return collectionsService.getCollectionList();
    }

    /**
     * 获取当前用户已收藏的视频 ID 列表。
     *
     * @return 统一响应结果
     */
    @Operation(summary = "获取已收藏视频 ID")
    @GetMapping("/videos")
    public Result getCollectedVideoIds(){
        return collectionsService.getCollectedVideoIds();
    }

    /**
     * 删除收藏夹。
     *
     * @param collectionId 收藏夹 ID
     * @return 统一响应结果
     */
    @Operation(summary = "删除收藏夹")
    @DeleteMapping("/{collectionId}")
    public Result deleteCollection(@PathVariable Integer collectionId){
        return collectionsService.deleteCollection(collectionId);
    }

    /**
     * 修改收藏夹。
     *
     * @param videoCollections 视频
     * @return 统一响应结果
     */
    @Operation(summary = "修改收藏夹")
    @PutMapping
    public Result updateCollection(@Validated(value = ValidGroup.Update.class)
                                       @RequestBody VideoCollections videoCollections){
        return collectionsService.updateCollection(videoCollections);
    }
}
