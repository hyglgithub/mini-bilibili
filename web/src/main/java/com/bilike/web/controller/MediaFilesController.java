package com.bilike.web.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bilike.common.exception.BiLikeException;
import com.bilike.common.utils.UserDTOHolder;
import com.bilike.model.dto.*;
import com.bilike.model.entity.MediaFiles;
import com.bilike.model.vo.PageResultVO;
import com.bilike.model.vo.UploadFileResultVO;
import com.bilike.web.service.MediaFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * MediaFilesController 组件。
 */
@Tag(name = "媒资文件管理接口")
@RestController
@Validated
@RequestMapping("/api/v1/media")
public class MediaFilesController {


    /**
     * 媒资文件服务
     */
    @Autowired
    private MediaFileService mediaFileService;


    /**
     * 媒资列表查询接口。
     *
     * @param userId 用户 ID
     * @param pageParams 分页查询参数
     * @param queryMediaParamsDto 媒资
     * @return 媒资分页查询结果
     */
    @Operation(summary = "媒资列表查询接口")
    @PostMapping("/files")
    public PageResultVO<MediaFiles> list(Long userId, PageParamsDTO pageParams, @Valid @RequestBody QueryMediaParamsDTO queryMediaParamsDto) {
        return mediaFileService.queryMediaFiles(userId, pageParams, queryMediaParamsDto);

    }


    /**
     * 上传文件。
     *
     * @param upload 加载
     * @param folder folder 参数
     * @param objectName 名称
     * @return 文件对象
     */
    @Operation(summary ="上传文件")
    @PostMapping(value = "/coursefile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadFileResultVO upload(@RequestPart("filedata") MultipartFile upload,
                                      @RequestParam(value = "folder", required = false) String folder,
                                      @RequestParam(value = "objectName", required = false) String objectName) {
        UploadFileParamsDTO uploadFileParamsDto = new UploadFileParamsDTO();
        uploadFileParamsDto.setFileSize(upload.getSize());
        String contentType = upload.getContentType();
        if (contentType.contains("image")) {
            uploadFileParamsDto.setFileType("001001");
        } else {
            uploadFileParamsDto.setFileType("001003");
        }
        uploadFileParamsDto.setRemark("");
        uploadFileParamsDto.setFilename(upload.getOriginalFilename());
        uploadFileParamsDto.setContentType(contentType);
        Long userId = UserDTOHolder.getUserDTO().getId();
        try {
            UploadFileResultVO uploadFileResultDto = mediaFileService.uploadFile(userId, uploadFileParamsDto, upload.getBytes(), folder, objectName);

            // 提交检测任务到异步线程
            processModerationAsync(uploadFileResultDto);

            return uploadFileResultDto;
        } catch (IOException e) {
            throw new BiLikeException("上传文件过程出错:" + e.getMessage());
        }
    }

    // 异步处理视频审核任务（本地放行模式：直接标记为审核通过）
    /**
     * 异步处理视频审核任务（本地放行模式）。
     *
     * @param uploadFileResultDto 文件
     */
    @Async
    void processModerationAsync(UploadFileResultVO uploadFileResultDto) {
        // 本地放行：不再提交审核任务，直接将审核状态置为通过(002004)
        boolean update = mediaFileService.update(new LambdaUpdateWrapper<MediaFiles>()
                .eq(MediaFiles::getId, uploadFileResultDto.getId())
                .set(MediaFiles::getAuditStatus, "002004")
                .set(MediaFiles::getRemark, "local-pass"));
    }
}
