package com.bilike.web.service.impl;

import com.bilike.model.entity.MediaFiles;
import org.springframework.transaction.annotation.Transactional;
import com.bilike.model.entity.MediaProcess;
import com.bilike.model.entity.MediaProcessHistory;
import com.bilike.web.mapper.MediaFilesMapper;
import com.bilike.web.mapper.MediaProcessHistoryMapper;
import com.bilike.web.mapper.MediaProcessMapper;
import com.bilike.web.service.MediaFileProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 媒资文件处理任务服务实现。
 */
@Slf4j
@Service
public class MediaFileProcessServiceImpl implements MediaFileProcessService {
    /**
     * 媒资处理数据访问接口
     */
    @Autowired
    private MediaProcessMapper mediaProcessMapper;
    /**
     * 注入的媒资处理History数据访问
     */
    @Autowired
    private MediaProcessHistoryMapper mediaProcessHistoryMapper;
    /**
     * 注入的媒资Files数据访问
     */
    @Autowired
    private MediaFilesMapper mediaFilesMapper;

    /**
     * 按分片拉取待处理的媒资任务。
     *
     * @param shardIndex 当前分片序号
     * @param shardTotal 分片总数
     * @param count 数量
     * @return 媒资列表
     */
    @Override
    public List<MediaProcess> getMediaProcessList(int shardIndex, int shardTotal, int count) {
        List<MediaProcess> mediaProcesses = mediaProcessMapper.selectListByShardIndex(shardTotal, shardIndex, count);
        return mediaProcesses;
    }

    // 实现如下
    /**
     * 启动指定媒资处理任务。
     *
     * @param id 主键 ID
     * @return 任务是否启动成功
     */
    public boolean startTask(long id) {
        int result = mediaProcessMapper.startTask(id);
        return result <= 0 ? false : true;
    }

    /**
     * 保存媒资处理任务完成状态。
     *
     * @param taskId 任务id
     * @param status 任务状态
     * @param fileId 文件id
     * @param url url
     * @param errorMsg 错误信息
     */
    @Override
    @Transactional
    public void saveProcessFinishStatus(Long taskId, String status, String fileId, String url, String errorMsg) {

        // 要更新的任务
        MediaProcess mediaProcess = mediaProcessMapper.selectById(taskId);
        if (mediaProcess == null) {
            return;
        }
        // 如果任务执行失败
        if (status.equals("3")) {
            // 更新MediaProcess表的状态
            mediaProcess.setStatus("3");
            mediaProcess.setFailCount(mediaProcess.getFailCount() + 1);// 失败次数加1
            mediaProcess.setErrormsg(errorMsg);
            mediaProcessMapper.updateById(mediaProcess);
            return;
        }
        // ======如果任务执行成功======
        // 文件表记录
        MediaFiles mediaFiles = mediaFilesMapper.selectById(fileId);
        // 更新media_file表中的url和
        mediaFiles.setUrl(url);
        mediaFilesMapper.updateById(mediaFiles);

        // 更新MediaProcess表的状态
        mediaProcess.setStatus("2");
        mediaProcess.setFinishDate(LocalDateTime.now());
        mediaProcess.setUrl(url);
        mediaProcessMapper.updateById(mediaProcess);

        // 将MediaProcess表记录插入到MediaProcessHistory表
        MediaProcessHistory mediaProcessHistory = new MediaProcessHistory();
        BeanUtils.copyProperties(mediaProcess, mediaProcessHistory);
        mediaProcessHistoryMapper.insert(mediaProcessHistory);

        // 从MediaProcess删除当前任务
        mediaProcessMapper.deleteById(taskId);
    }
}
