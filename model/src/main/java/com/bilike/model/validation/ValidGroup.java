package com.bilike.model.validation;

import jakarta.validation.groups.Default;

/**
 * Bean Validation 校验分组定义。
 */
public interface ValidGroup extends Default {

    /**
     * 新增操作校验分组。
     */
    interface Create extends ValidGroup{

    }

    /**
     * 修改操作校验分组。
     */
    interface Update extends ValidGroup{

    }

    /**
     * 查询操作校验分组。
     */
    interface Query extends ValidGroup{

    }

    /**
     * 删除操作校验分组。
     */
    interface Delete extends ValidGroup{

    }
}
