package com.bilike.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.entity.VideoType;
import com.bilike.web.mapper.VideoTypeMapper;
import com.bilike.web.service.VideoTypeService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 视频类型表 服务实现类
 * </p>
 *
 * @author 欢迎光临
 * @since 2024-07-31
 */
@Service
public class VideoTypeServiceImpl extends ServiceImpl<VideoTypeMapper, VideoType> implements VideoTypeService {

}
