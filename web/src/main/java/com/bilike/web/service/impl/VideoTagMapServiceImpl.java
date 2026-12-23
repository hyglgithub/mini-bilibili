package com.bilike.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.entity.VideoTagMap;
import com.bilike.web.mapper.VideoTagMapMapper;
import com.bilike.web.service.VideoTagMapService;
import org.springframework.stereotype.Service;

/**
 * 视频与标签映射表 服务实现类。
 */
@Service
public class VideoTagMapServiceImpl extends ServiceImpl<VideoTagMapMapper, VideoTagMap> implements VideoTagMapService {

}
