package com.bilike.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.entity.VideoStatus;
import com.bilike.web.mapper.VideoStatusMapper;
import com.bilike.web.service.VideoStatusService;
import org.springframework.stereotype.Service;

/**
 * 视频状态表 服务实现类。
 */
@Service
public class VideoStatusServiceImpl extends ServiceImpl<VideoStatusMapper, VideoStatus> implements VideoStatusService {

}
