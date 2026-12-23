package com.bilike.web.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.common.exception.BiLikeException;
import com.bilike.model.dto.*;
import com.bilike.model.entity.MediaFiles;
import com.bilike.model.entity.MediaProcess;
import com.bilike.model.vo.PageResultVO;
import com.bilike.model.vo.UploadFileResultVO;
import com.bilike.web.mapper.MediaFilesMapper;
import com.bilike.web.mapper.MediaProcessMapper;
import com.bilike.web.service.MediaFileService;
import com.j256.simplemagic.ContentInfo;
import com.j256.simplemagic.ContentInfoUtil;
import io.minio.*;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * 媒资文件服务实现，负责分片上传、合并、转码与审核。
 */
@Slf4j
@Service
public class MediaFileServiceImpl extends ServiceImpl<MediaFilesMapper, MediaFiles> implements MediaFileService{

    /**
     * 媒资Files数据访问接口
     */
    @Autowired
    MediaFilesMapper mediaFilesMapper;

    /**
     * 注入的媒资处理数据访问
     */
    @Autowired
    MediaProcessMapper mediaProcessMapper;

    /**
     * 注入的 MinIO 客户端
     */
    @Autowired
    MinioClient minioClient;

    /**
     * 注入的bucketfiles
     */
    @Value("${minio.bucket.mediafiles}")
    private String bucket_files;

    /**
     * 配置属性：video_files
     */
    @Value("${minio.bucket.videofiles}")
    private String video_files;

    /**
     * 上传文件到 MinIO 对象存储。
     *
     * @param userId 用户 ID
     * @param uploadFileParamsDto 文件信息
     * @param bytes 文件字节数组
     * @param folder 桶下边的子目录
     * @param objectName 对象名称
     * @return 文件对象
     */
    @Override
    public UploadFileResultVO uploadFile(Long userId, UploadFileParamsDTO uploadFileParamsDto, byte[] bytes, String folder, String objectName) {
        String fileMD5 = DigestUtils.md5DigestAsHex(bytes);
        if (StrUtil.isEmpty(folder)) {
            // 如果目录不存在，则自动生成一个目录
            folder = getFileFolder(true, true, true);
        } else if (!folder.endsWith("/")) {
            // 如果目录末尾没有 / ，替他加一个
            folder = folder + "/";
        }
        if (StrUtil.isEmpty(objectName)) {
            // 如果文件名为空，则设置其默认文件名为文件的md5码 + 文件后缀名
            String filename = uploadFileParamsDto.getFilename();
            objectName = fileMD5 + filename.substring(filename.lastIndexOf("."));
        }
        objectName = folder + objectName;
        try {
            // 上传文件到minio
            addMediaFilesToMinIO(bytes, bucket_files, objectName);
            // 获取当前代理对象
            MediaFileService proxy = (MediaFileService) AopContext.currentProxy();
            // 将文件信息添加到文件表(代理对象调用，避免事务失效)
            MediaFiles mediaFiles = proxy.addMediaFilesToDB(userId, uploadFileParamsDto, objectName, fileMD5, bucket_files);
            // 构建返回值
            UploadFileResultVO uploadFileResultDto = new UploadFileResultVO();
            BeanUtils.copyProperties(mediaFiles, uploadFileResultDto);
            return uploadFileResultDto;
        } catch (Exception e) {
            log.debug("上传过程中出错：{}", e.getMessage());
            throw new BiLikeException("上传过程中出错" + e.getMessage());
        }
    }

    /**
     * 将媒资文件信息写入数据库。
     *
     * @param userId 用户id
     * @param uploadFileParamsDto 上传文件的信息
     * @param objectName 对象名称
     * @param fileMD5 文件的md5码
     * @param bucket 桶
     * @return 媒资对象
     */
    @Transactional
    public MediaFiles addMediaFilesToDB(Long userId, UploadFileParamsDTO uploadFileParamsDto, String objectName, String fileMD5, String bucket) {
        // 根据文件名获取Content-Type
        String contentType = getContentType(objectName);
        // 保存到数据库
        MediaFiles mediaFiles = mediaFilesMapper.selectById(fileMD5);
        if (mediaFiles == null) {
            mediaFiles = new MediaFiles();
            BeanUtils.copyProperties(uploadFileParamsDto, mediaFiles);
            mediaFiles.setId(fileMD5);
            mediaFiles.setFileId(fileMD5);
            mediaFiles.setUserId(userId);
            mediaFiles.setBucket(bucket);
            mediaFiles.setCreateDate(LocalDateTime.now());
            mediaFiles.setStatus("1");
            mediaFiles.setFilePath(objectName);
            if (contentType.contains("image") || contentType.contains("mp4")) {
                mediaFiles.setUrl("/" + bucket + "/" + objectName);
            }
            // 查阅数据字典，002003表示未审核
            mediaFiles.setAuditStatus("002002");
        }
        int insert = mediaFilesMapper.insert(mediaFiles);
        if (insert <= 0) {
            BiLikeException.cast("保存文件信息失败");
        }
        // 如果是avi视频，则额外添加至视频待处理表
        addWaitingTask(mediaFiles);
        return mediaFiles;
    }

    /**
     * 新增待处理的媒资转码任务。
     *
     * @param mediaFiles 媒资文件信息
     */
    private void addWaitingTask(MediaFiles mediaFiles) {

        // 文件名称
        String filename = mediaFiles.getFilename();
        // 文件扩展名
        String extension = filename.substring(filename.lastIndexOf("."));
        // 获取文件的 mimeType
        String mimeType = getContentType(extension);
        if (mimeType.equals("video/x-msvideo")) {// 如果是avi视频写入待处理任务
            MediaProcess mediaProcess = new MediaProcess();
            BeanUtils.copyProperties(mediaFiles, mediaProcess);
            // 状态是未处理
            mediaProcess.setStatus("1");
            mediaProcess.setCreateDate(LocalDateTime.now());
            mediaProcess.setFailCount(0);// 失败次数默认0
            mediaProcess.setUrl(null);
            int processInsert = mediaProcessMapper.insert(mediaProcess);
            if (processInsert <= 0) {
                BiLikeException.cast("保存avi视频到待处理表失败");
            }
        }

    }

    /**
     * 检查对象存储中文件是否存在或上传参数是否合法。
     *
     * @param fileMd5 文件的md5
     * @return 文件是否合法或存在
     */
    @Override
    public Boolean checkFile(String fileMd5) {
        MediaFiles mediaFiles = mediaFilesMapper.selectById(fileMd5);
        // 数据库中不存在，则直接返回false 表示不存在
        if (mediaFiles == null) {
            return false;
        }
        // 若数据库中存在，根据数据库中的文件信息，则继续判断bucket中是否存在
        try {
            InputStream inputStream = minioClient.getObject(GetObjectArgs
                    .builder()
                    .bucket(mediaFiles.getBucket())
                    .object(mediaFiles.getFilePath())
                    .build());
            if (inputStream == null) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * 检查分片是否已上传。
     *
     * @param fileMd5 文件 MD5 值
     * @param chunkIndex 分片序号
     * @return 分片是否已存在
     */
    @Override
    public Boolean checkChunk(String fileMd5, int chunkIndex) {
        // 获取分块目录
        String chunkFileFolderPath = getChunkFileFolderPath(fileMd5);
        String chunkFilePath = chunkFileFolderPath + chunkIndex;
        try {
            // 判断分块是否存在
            InputStream inputStream = minioClient.getObject(GetObjectArgs
                    .builder()
                    .bucket(video_files)
                    .object(chunkFilePath)
                    .build());
            // 不存在返回false
            if (inputStream == null) {
                return false;
            }
        } catch (Exception e) {
            // 出异常也返回false
            return false;
        }
        // 否则返回true
        return true;
    }

    /**
     * 上传单个媒资分片。
     *
     * @param fileMd5 文件MD5
     * @param chunk 分块序号
     * @param bytes 文件字节
     * @return 是否执行成功
     */
    @Override
    public Boolean uploadChunk(String fileMd5, int chunk, byte[] bytes) {
        // 分块文件路径
        String chunkFilePath = getChunkFileFolderPath(fileMd5) + chunk;
        try {
            // 上传文件到minio
            addMediaFilesToMinIO(bytes, video_files, chunkFilePath);
            return true;
        } catch (Exception e) {
            log.debug("上传分块文件：{}失败：{}", chunkFilePath, e.getMessage());
        }
        // 文件上传失败
        return false;
    }

    /**
     * 合并已上传的视频分片。
     *
     * @param userId 用户 ID
     * @param fileMd5 文件 MD5 值
     * @param chunkTotal 分片总数
     * @param uploadFileParamsDto 文件
     * @return 分片是否合并成功
     */
    @Override
    public Boolean mergeChunks(Long userId, String fileMd5, int chunkTotal, UploadFileParamsDTO uploadFileParamsDto) {
        // 分块文件所在目录
        String chunkFileFolderPath = getChunkFileFolderPath(fileMd5);
        // 找到所有的分块文件
        List<ComposeSource> sources = Stream.iterate(0, i -> ++i).limit(chunkTotal).map(i -> ComposeSource.builder().bucket(video_files).object(chunkFileFolderPath + i).build()).collect(Collectors.toList());
        // 源文件名称
        String filename = uploadFileParamsDto.getFilename();
        // 扩展名
        String extension = filename.substring(filename.lastIndexOf("."));
        // 合并后文件的objectname
        String objectName = getFilePathByMd5(fileMd5, extension);
        // 指定合并后的objectName等信息
        ComposeObjectArgs composeObjectArgs = ComposeObjectArgs.builder()
                .bucket(video_files)
                .object(objectName)// 合并后的文件的objectname
                .sources(sources)// 指定源文件
                .build();
        // ===========合并文件============
        // 报错size 1048576 must be greater than 5242880，minio默认的分块文件大小为5M
        try {
            minioClient.composeObject(composeObjectArgs);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("合并文件出错,bucket:{},objectName:{},错误信息:{}", video_files, objectName, e.getMessage());
            return false;
        }

        // ===========校验合并后的和源文件是否一致，视频上传才成功===========
        // 先下载合并后的文件
        File file = downloadFileFromMinIO(video_files, objectName);
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            // 计算合并后文件的md5
            String mergeFile_md5 = DigestUtils.md5DigestAsHex(fileInputStream);
            // 比较原始md5和合并后文件的md5
            if (!fileMd5.equals(mergeFile_md5)) {
                log.error("校验合并文件md5值不一致,原始文件:{},合并文件:{}", fileMd5, mergeFile_md5);
                return false;
            }
            // 文件大小
            uploadFileParamsDto.setFileSize(file.length());
        } catch (Exception e) {
            log.error("文件校验失败");
            return false;
        }

        // ==============将文件信息入库============
        MediaFiles mediaFiles = addMediaFilesToDB(userId, uploadFileParamsDto, objectName, fileMd5, video_files);
        if (mediaFiles == null) {
            log.info("文件入库失败");
            return false;
        }
        // ==========清理分块文件=========
        clearChunkFiles(chunkFileFolderPath, chunkTotal);

        return true;
    }

    /**
     * 从 MinIO 下载文件到本地。
     *
     * @param bucket 桶
     * @param objectName 对象名称
     * @return 文件对象
     */
    public File downloadFileFromMinIO(String bucket,String objectName){
        // 临时文件
        File minioFile = null;
        FileOutputStream outputStream = null;
        try{
            InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .build());
            // 创建临时文件
            minioFile=File.createTempFile("minio", ".merge");
            outputStream = new FileOutputStream(minioFile);
            IOUtils.copy(stream,outputStream);
            return minioFile;
        } catch (Exception e) {
            throw new BiLikeException("从MinIO下载文件失败:" + e.getMessage());
        }finally {
            if(outputStream!=null){
                try {
                    outputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * 根据文件 ID 查询媒资信息。
     *
     * @param id 主键 ID
     * @return 媒资对象
     */
    @Override
    public MediaFiles getFileById(String id) {
        MediaFiles mediaFiles = mediaFilesMapper.selectById(id);
        if (mediaFiles == null || !StringUtils.hasLength(mediaFiles.getUrl())) {
            BiLikeException.cast("视频还没有转码处理");
        }
        return mediaFiles;
    }

    /**
     * 根据 MD5 获取分片文件路径。
     *
     * @param fileMd5 文件MD5
     * @param extension 文件扩展名
     * @return 字符串结果
     */
    public String getFilePathByMd5(String fileMd5, String extension) {
        return fileMd5.substring(0, 1) + "/" + fileMd5.substring(1, 2) + "/" + fileMd5 + "/" + fileMd5 + extension;
    }

    /**
     * 上传媒资文件到 MinIO 对象存储。
     *
     * @param filePath 本地文件路径
     * @param bucket 桶
     * @param objectName 对象名称
     * @return 是否执行成功
     */
    public Boolean addMediaFilesToMinIO(String filePath, String bucket, String objectName) {
        String contentType = getContentType(objectName);
        try {
            UploadObjectArgs uploadObjectArgs = UploadObjectArgs.builder()
                    .bucket(bucket)// 桶
                    .filename(filePath) // 指定本地文件路径
                    .object(objectName)// 对象名 放在子目录下
                    .contentType(contentType)// 设置媒体文件类型
                    .build();
            // 上传文件
            minioClient.uploadObject(uploadObjectArgs);
            log.debug("上传文件到minio成功,bucket:{},objectName:{},错误信息:{}",bucket,objectName);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("上传文件出错,bucket:{},objectName:{},错误信息:{}",bucket,objectName,e.getMessage());
        }
        return false;
    }


    /**
     * 获取分片文件。
     *
     * @param fileMd5 文件 MD5 值
     * @return 字符串结果
     */
    private String getChunkFileFolderPath(String fileMd5) {
        return fileMd5.substring(0, 1) + "/" + fileMd5.substring(1, 2) + "/" + fileMd5 + "/" + "chunk" + "/";
    }

    /**
     * 上传媒资文件到 MinIO 对象存储。
     *
     * @param bytes 文件字节数组
     * @param bucket 桶
     * @param objectName 对象名称 23/02/15/porn.mp4
     */
    public void addMediaFilesToMinIO(byte[] bytes, String bucket, String objectName) {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
        String contentType = getContentType(objectName);
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(byteArrayInputStream, byteArrayInputStream.available(), -1)
                    .contentType(contentType)
                    .build());
        } catch (Exception e) {
            log.debug("上传到文件系统出错:{}", e.getMessage());
            throw new RuntimeException("上传到文件系统出错");
        }
    }

    /**
     * 获取文件 MIME 类型。
     *
     * @param objectName 对象名称
     * @return 字符串结果
     */
    private static String getContentType(String objectName) {
        String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE; // 默认content-type为未知二进制流
        if (objectName.contains(".")) { // 判断对象名是否包含 .
            // 有, 则划分出扩展名
            String extension = objectName.substring(objectName.lastIndexOf("."));
            // 根据扩展名得到content-type，如果为未知扩展名，例如 .abc之类的东西，则会返回null
            ContentInfo extensionMatch = ContentInfoUtil.findExtensionMatch(extension);
            // 如果得到了正常的content-type，则重新赋值，覆盖默认类型
            if (extensionMatch != null) {
                contentType = extensionMatch.getMimeType();
            }
        }
        return contentType;
    }

    /**
     * 计算文件 MD5 校验值。
     *
     * @param file 上传文件
     * @return 字符串结果
     */
    private String getFileMd5(File file) {
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            String fileMd5 = DigestUtils.md5DigestAsHex(fileInputStream);
            return fileMd5;
        } catch (Exception e) {
            throw new BiLikeException("计算文件MD5失败:" + e.getMessage());
        }
    }

    /**
     * 获取文件。
     *
     * @param year 是否包含年
     * @param month 是否包含月
     * @param day 是否包含日
     * @return 字符串结果
     */

    private String getFileFolder(boolean year, boolean month, boolean day) {
        StringBuffer stringBuffer = new StringBuffer();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String dateString = dateFormat.format(new Date());
        String[] split = dateString.split("-");
        if (year) {
            stringBuffer.append(split[0]).append("/");
        }
        if (month) {
            stringBuffer.append(split[1]).append("/");
        }
        if (day) {
            stringBuffer.append(split[2]).append("/");
        }
        return stringBuffer.toString();
    }


    /**
     * 分页查询媒资文件列表。
     *
     * @param userId 用户 ID
     * @param pageParams 分页查询参数
     * @param queryMediaParamsDto 媒资
     * @return 媒资分页查询结果
     */
    @Override
    public PageResultVO<MediaFiles> queryMediaFiles(Long userId, PageParamsDTO pageParams, QueryMediaParamsDTO queryMediaParamsDto) {
        // 构建查询条件对象
        LambdaQueryWrapper<MediaFiles> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(!StrUtil.isEmpty(queryMediaParamsDto.getFileName()), MediaFiles::getFilename, queryMediaParamsDto.getFileName());
        queryWrapper.eq(!StrUtil.isEmpty(queryMediaParamsDto.getFileType()), MediaFiles::getFileType, queryMediaParamsDto.getFileType());
        queryWrapper.eq(userId != null, MediaFiles::getUserId, userId);
        // 分页对象
        Page<MediaFiles> page = new Page<>(pageParams.getPageNo(), pageParams.getPageSize());
        // 查询数据内容获得结果
        Page<MediaFiles> pageResult = mediaFilesMapper.selectPage(page, queryWrapper);
        // 获取数据列表
        List<MediaFiles> list = pageResult.getRecords();
        // 获取数据总数
        long total = pageResult.getTotal();
        // 构建结果集
        PageResultVO<MediaFiles> mediaListResult = new PageResultVO<>(list, total, pageParams.getPageNo(), pageParams.getPageSize());
        return mediaListResult;
    }

    /**
     * 清理已合并的分片临时文件。
     *
     * @param chunkFileFolderPath 分块文件路径
     * @param chunkTotal 分块文件总数
     */
    private void clearChunkFiles(String chunkFileFolderPath, int chunkTotal) {
        Iterable<DeleteObject> objects = Stream.iterate(0, i -> ++i)
                .limit(chunkTotal)
                .map(i -> new DeleteObject(chunkFileFolderPath + i))
                .collect(Collectors.toList());
        RemoveObjectsArgs removeObjectsArgs = RemoveObjectsArgs.builder()
                .bucket(video_files)
                .objects(objects)
                .build();
        Iterable<Result<DeleteError>> results = minioClient.removeObjects(removeObjectsArgs);
        // 要想真正删除
        results.forEach(f -> {
            try {
                DeleteError deleteError = f.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 拉取待内容审核的媒资文件。
     *
     * @param count 数量
     * @return 媒资列表
     */
    @Override
    public List<MediaFiles> getMediaToBeModerationList(int count) {
        List<MediaFiles> mediaToBeModerationList = mediaFilesMapper.getMediaToBeModerationList(count);
        return mediaToBeModerationList;
    }
}
