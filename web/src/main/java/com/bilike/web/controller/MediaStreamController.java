package com.bilike.web.controller;

import cn.hutool.core.util.StrUtil;
import com.bilike.model.entity.MediaFiles;
import com.bilike.web.service.MediaFileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.ObjectStat;
import io.minio.StatObjectArgs;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaTypeFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 媒资文件流式播放接口，支持 HTTP Range 以便浏览器拖动进度条。
 */
@RestController
@Validated
@RequestMapping("/api/media/stream")
public class MediaStreamController {

    @Autowired
    private MediaFileService mediaFileService;

    @Autowired
    private MinioClient minioClient;

    @GetMapping("/{mediaId}")
    public void stream(@PathVariable String mediaId,
                       @RequestHeader(value = HttpHeaders.RANGE, required = false) String range,
                       HttpServletResponse response) throws Exception {
        MediaFiles file = mediaFileService.getFileById(mediaId);
        if (file == null || StrUtil.isEmpty(file.getUrl())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String bucket = file.getBucket();
        String object = file.getFilePath();
        ObjectStat stat = minioClient.statObject(
                StatObjectArgs.builder().bucket(bucket).object(object).build());
        long size = stat.length();
        long start = 0;
        long end = size - 1;
        boolean partial = false;
        if (StrUtil.isNotBlank(range) && range.startsWith("bytes=")) {
            String[] parts = range.substring(6).split("-", 2);
            if (parts.length == 2) {
                if (StrUtil.isNotBlank(parts[0])) {
                    start = Math.min(Long.parseLong(parts[0]), size - 1);
                }
                if (StrUtil.isNotBlank(parts[1])) {
                    end = Math.min(Long.parseLong(parts[1]), size - 1);
                } else {
                    end = Math.min(start + 1024 * 1024 - 1, size - 1);
                }
                if (parts[0].isEmpty()) {
                    start = Math.max(0, size - Long.parseLong(parts[1]));
                }
                partial = true;
            }
        }
        long length = end - start + 1;
        response.setStatus(partial ? HttpServletResponse.SC_PARTIAL_CONTENT : HttpServletResponse.SC_OK);
        response.setContentType(MediaTypeFactory.getMediaType(file.getFilename())
                .orElse(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM).toString());
        response.setHeader(HttpHeaders.ACCEPT_RANGES, "bytes");
        response.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(length));
        if (partial) {
            response.setHeader(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + size);
        }
        try (InputStream in = minioClient.getObject(GetObjectArgs.builder()
                     .bucket(bucket).object(object).offset(start).length(length).build());
             OutputStream out = response.getOutputStream()) {
            in.transferTo(out);
        } catch (IOException e) {
            // 客户端中断下载时无需向已提交的响应继续写入
        }
    }
}
