package com.bilike.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.entity.VideoTags;
import com.bilike.web.mapper.VideoTagsMapper;
import com.bilike.web.service.VideoTagsService;
import org.springframework.stereotype.Service;

/**
 * 视频标签表 服务实现类。
 */
@Service
public class VideoTagsServiceImpl extends ServiceImpl<VideoTagsMapper, VideoTags> implements VideoTagsService {

}
