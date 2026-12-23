package com.bilike.web.task;

import com.bilike.common.utils.ModerationUtil;
import com.bilike.common.utils.Mp4VideoUtil;
import com.bilike.model.entity.MediaFiles;
import com.bilike.model.entity.MediaProcess;
import com.bilike.web.service.MediaFileProcessService;
import com.bilike.web.service.MediaFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 视频转码与审核任务（由 bili.task.enabled 开关控制，默认关闭）。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "bili.task.enabled", havingValue = "true")
public class MediaTask {

    /** 每个分片任务一次最多取多少条。 */
    private static final int SCHEDULED_COUNT = 3;
    /** 处理失败。 */
    private static final String STATUS_FAILED = "3";
    /** 处理成功。 */
    private static final String STATUS_SUCCESS = "2";
    /** 审核通过。 */
    private static final String AUDIT_PASS = "002004";
    /** 审核不通过。 */
    private static final String AUDIT_REJECT = "002001";

    @Autowired
    private MediaFileProcessService mediaFileProcessService;
    @Autowired
    private MediaFileService mediaFileService;
    @Autowired
    private ModerationUtil moderationUtil;

    @Value("${videoprocess.ffmpegpath:}")
    private String ffmpegPath;

    public void videoJobHandler0() {
        processMedia(0);
    }

    public void videoJobHandler1() {
        processMedia(1);
    }

    public void videoJobHandler2() {
        processMedia(2);
        moderationVideo();
    }

    private void processMedia(int scheduledId) {
        if (ffmpegPath == null || ffmpegPath.isBlank()) {
            log.info("ffmpeg 未配置，跳过视频转码任务");
            return;
        }
        List<MediaProcess> tasks = mediaFileProcessService.getMediaProcessList(scheduledId, SCHEDULED_COUNT, 1);
        log.info("取到视频转码任务数: {}", tasks.size());
        tasks.forEach(this::processOne);
    }

    private void processOne(MediaProcess task) {
        Long taskId = task.getId();
        String fileId = task.getFileId();
        if (!mediaFileProcessService.startTask(taskId)) {
            log.debug("抢占任务失败,任务id:{}", taskId);
            return;
        }

        String bucket = task.getBucket();
        String objectName = task.getFilePath();
        File source = mediaFileService.downloadFileFromMinIO(bucket, objectName);
        if (source == null) {
            fail(taskId, fileId, "下载视频到本地失败", bucket, objectName);
            return;
        }

        File mp4File;
        try {
            mp4File = File.createTempFile("minio", ".mp4");
        } catch (IOException e) {
            log.debug("创建临时文件异常,{}", e.getMessage());
            fail(taskId, fileId, "创建临时文件异常", bucket, objectName);
            return;
        }

        String mp4Name = fileId + ".mp4";
        String mp4Path = mp4File.getAbsolutePath();
        String result = new Mp4VideoUtil(ffmpegPath, source.getAbsolutePath(), mp4Name, mp4Path).generateMp4();
        if (!"success".equals(result)) {
            log.debug("视频转码失败,原因:{},bucket:{},objectName:{}", result, bucket, objectName);
            mediaFileProcessService.saveProcessFinishStatus(taskId, STATUS_FAILED, fileId, null, result);
            return;
        }

        if (!mediaFileService.addMediaFilesToMinIO(mp4Path, bucket, mp4Name)) {
            fail(taskId, fileId, "上传mp4到minio失败", bucket, objectName);
            return;
        }

        String url = bucket + "/" + getFilePath(fileId, ".mp4");
        mediaFileProcessService.saveProcessFinishStatus(taskId, STATUS_SUCCESS, fileId, url, "任务成功");
    }

    private void fail(Long taskId, String fileId, String reason, String bucket, String objectName) {
        log.debug("{},任务id:{},bucket:{},objectName:{}", reason, taskId, bucket, objectName);
        mediaFileProcessService.saveProcessFinishStatus(taskId, STATUS_FAILED, fileId, null, reason);
    }

    private void moderationVideo() {
        List<MediaFiles> mediaList = mediaFileService.getMediaToBeModerationList(1);
        log.info("取到视频审核任务数: {}", mediaList.size());
        mediaList.forEach(media -> {
            String result = moderationUtil.videoModerateSecond(media.getRemark());
            if ("SUCCESS".equals(result)) {
                media.setAuditStatus(AUDIT_PASS);
                mediaFileService.updateById(media);
            } else if (!"PROCESSING".equals(result)) {
                media.setAuditStatus(AUDIT_REJECT);
                mediaFileService.updateById(media);
            }
        });
    }

    private String getFilePath(String fileMd5, String fileExt) {
        return fileMd5.substring(0, 1) + "/" + fileMd5.substring(1, 2) + "/" + fileMd5 + "/" + fileMd5 + fileExt;
    }
}
