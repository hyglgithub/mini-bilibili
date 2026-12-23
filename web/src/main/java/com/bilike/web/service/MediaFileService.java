package com.bilike.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.model.dto.*;
import com.bilike.model.entity.MediaFiles;
import com.bilike.model.vo.PageResultVO;
import com.bilike.model.vo.UploadFileResultVO;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 媒资文件分片上传、转码与审核服务接口。
 */
public interface MediaFileService extends IService<MediaFiles> {

    /**
     * 分页查询媒资文件列表。
     *
     * @param userId 用户 ID
     * @param pageParams 分页参数
     * @param queryMediaParamsDto 查询条件
     * @return 媒资分页查询结果
     */
    PageResultVO<MediaFiles> queryMediaFiles(Long userId, PageParamsDTO pageParams, QueryMediaParamsDTO queryMediaParamsDto);


    /**
     * 上传文件到 MinIO 对象存储。
     *
     * @param userId 用户id
     * @param uploadFileParamsDto 文件信息
     * @param bytes 文件字节数组
     * @param folder 桶下边的子目录
     * @param objectName 对象名称
     * @return 文件对象
     */
    UploadFileResultVO uploadFile(Long userId, UploadFileParamsDTO uploadFileParamsDto, byte[] bytes, String folder, String objectName);

    /**
     * 将媒资文件信息写入数据库。
     *
     * @param userId 用户id
     * @param uploadFileParamsDto 上传文件的信息
     * @param objectName 对象名称
     * @param fileMD5 文件md5码
     * @param bucket 桶
     * @return 媒资对象
     */
    MediaFiles addMediaFilesToDB(Long userId, UploadFileParamsDTO uploadFileParamsDto, String objectName, String fileMD5, String bucket);

    /**
     * 检查对象存储中文件是否存在或上传参数是否合法。
     *
     * @param fileMd5 文件的md5
     * @return 文件是否合法或存在
     */
    Boolean checkFile(String fileMd5);

    /**
     * 检查分片是否已上传。
     *
     * @param fileMd5 文件的MD5
     * @param chunkIndex 分块序号
     * @return 分片是否已存在
     */
    Boolean checkChunk(String fileMd5, int chunkIndex);

    /**
     * 上传单个媒资分片。
     *
     * @param fileMd5 文件MD5
     * @param chunk 分块序号
     * @param bytes 文件字节
     * @return 是否执行成功
     */
    Boolean uploadChunk(String fileMd5, int chunk, byte[] bytes);

    /**
     * 合并已上传的视频分片。
     *
     * @param userId id
     * @param fileMd5 文件MD5
     * @param chunkTotal 分块数量
     * @param uploadFileParamsDto 文件信息
     * @return 分片是否合并成功
     */
    Boolean mergeChunks(Long userId, String fileMd5, int chunkTotal, UploadFileParamsDTO uploadFileParamsDto) throws IOException;

    /**
     * 根据文件 ID 查询媒资信息。
     *
     * @param mediaId 媒资文件 ID
     * @return 媒资对象
     */
    MediaFiles getFileById(String mediaId);

    /**
     * 从 MinIO 下载文件到本地。
     *
     * @param bucket minio中的桶
     * @param objectName minio中的对象名称
     * @return 文件对象
     */
    File downloadFileFromMinIO(String bucket, String objectName);

    /**
     * 上传媒资文件到 MinIO 对象存储。
     *
     * @param filePath 本地文件路径
     * @param bucket 上传到的桶
     * @param objectName 上传到的objectName
     * @return 是否执行成功
     */
    Boolean addMediaFilesToMinIO(String filePath, String bucket, String objectName);

    /**
     * 根据 MD5 获取分片文件路径。
     *
     * @param fileMd5 文件md5
     * @param extension 文件后缀名
     * @return 字符串结果
     */
    String getFilePathByMd5(String fileMd5, String extension);

    /**
     * 拉取待内容审核的媒资文件。
     *
     * @param count 要获取的数量
     * @return 媒资列表
     */
    List<MediaFiles> getMediaToBeModerationList(int count);

}
