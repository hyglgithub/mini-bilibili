package com.bilike.web.service;

import com.bilike.common.utils.Result;
import com.bilike.model.dto.GetOssStsParamDTO;
import org.springframework.stereotype.Service;

/**
 * 对象存储临时凭证服务接口。
 */
@Service
public interface OssStsService {

    /**
     * 获取图片上传所需的 OSS 临时凭证。
     *
     * @param userId 用户 ID
     * @param getOssStsParam OSS 临时凭证请求参数
     * @return 图片上传临时凭证响应
     */
    Result getOssStsImage(Long userId, GetOssStsParamDTO getOssStsParam);

    /**
     * 获取视频上传所需的 OSS 临时凭证。
     *
     * @param userId 用户 ID
     * @param suffix 文件后缀名
     * @return 视频上传临时凭证响应
     */
    Result getOssStsVideo(Long userId, String suffix);

    /**
     * 检查对象存储中文件是否存在或上传参数是否合法。
     *
     * @param userId 用户 ID
     * @param fileName 文件名称
     * @return 文件是否合法或存在
     */
    boolean checkFile(Long userId, String fileName);

    /**
     * 标记文件上传完成并触发后续处理。
     *
     * @param userId 用户 ID
     * @param fileName 文件名称
     */
    void FinishFileUpload(Long userId, String fileName);
}
