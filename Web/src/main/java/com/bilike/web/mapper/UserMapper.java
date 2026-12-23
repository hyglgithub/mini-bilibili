package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}