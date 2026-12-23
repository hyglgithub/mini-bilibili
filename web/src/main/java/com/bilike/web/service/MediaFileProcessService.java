package com.bilike.web.service;

import com.bilike.model.entity.MediaProcess;

import java.util.List;

/**
 * 媒资文件处理任务服务接口。
 */
public interface MediaFileProcessService {

    /**
     * 按分片拉取待处理的媒资任务。
     *
     * @param shardIndex 分片序号
     * @param shardTotal 分片总数
     * @param count 获取记录数
     * @return 媒资列表
     */
    public List<MediaProcess> getMediaProcessList(int shardIndex, int shardTotal, int count);

    /**
     * 启动指定媒资处理任务。
     *
     * @param id 任务id
     * @return 任务是否启动成功
     */
    public boolean startTask(long id);


    /**
     * 保存媒资处理任务完成状态。
     *
     * @param taskId 任务id
     * @param status 任务状态
     * @param fileId 文件id
     * @param url url
     * @param errorMsg 错误信息
     */
    void saveProcessFinishStatus(Long taskId,String status,String fileId,String url,String errorMsg);
}
