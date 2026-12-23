package com.bilike.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bilike.model.entity.Menu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 菜单数据访问接口。
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 根据用户 ID 查询权限列表。
     *
     * @param userId 用户 ID
     * @return 对象列表
     */
    List<String> selectPermsByUserId(Long userId);
}
