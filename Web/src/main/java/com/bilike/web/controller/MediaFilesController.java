package com.bilike.web.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bilike.common.exception.BiLikeException;
import com.bilike.model.dto.*;
import com.bilike.model.entity.MediaFiles;
import com.bilike.web.service.MediaFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author Mr.M
 * @version 1.0
 * @description 媒资文件管理接口
 * @date 2022/9/6 11:29
 */
@Tag(name = "媒资文件管理接口")
@RestController
@RequestMapping("/api/v1/media")
public class MediaFilesController {


    @Autowired
    private MediaFileService mediaFileService;


    @Operation(summary = "媒资列表查询接口")
    @PostMapping("/files")
    public PageResult<MediaFiles> list(Long userId, PageParams pageParams, @RequestBody QueryMediaParamsDto queryMediaParamsDto) {
        return mediaFileService.queryMediaFiles(userId, pageParams, queryMediaParamsDto);

    }


    @Operation(summary ="上传文件")
    @PostMapping(value = "/coursefile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadFileResultDto upload(@RequestPart("filedata") MultipartFile upload,
                                      @RequestParam(value = "folder", required = false) String folder,
                                      @RequestParam(value = "objectName", required = false) String objectName) {
        UploadFileParamsDto uploadFileParamsDto = new UploadFileParamsDto();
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
        Long userId = 1232141425L;
        try {
            UploadFileResultDto uploadFileResultDto = mediaFileService.uploadFile(userId, uploadFileParamsDto, upload.getBytes(), folder, objectName);

            // 提交检测任务到异步线程
            processModerationAsync(uploadFileResultDto);

            return uploadFileResultDto;
        } catch (IOException e) {
            throw new BiLikeException("上传文件过程出错:" + e.getMessage());
        }
    }

    // 异步处理视频审核任务（本地放行模式：直接标记为审核通过）
    @Async
    void processModerationAsync(UploadFileResultDto uploadFileResultDto) {
        // 本地放行：不再提交审核任务，直接将审核状态置为通过(002004)
        boolean update = mediaFileService.update(new LambdaUpdateWrapper<MediaFiles>()
                .eq(MediaFiles::getId, uploadFileResultDto.getId())
                .set(MediaFiles::getAuditStatus, "002004")
                .set(MediaFiles::getRemark, "local-pass"));
    }
}
