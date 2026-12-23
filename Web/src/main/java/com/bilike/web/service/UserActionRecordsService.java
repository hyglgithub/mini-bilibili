package com.bilike.web.service;

import com.bilike.model.entity.UserActionRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.web.cache.ActionRecord;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author hygl
 * @since 2024-12-06
 */
public interface UserActionRecordsService extends IService<UserActionRecord> {

    /**
     * 把缓存持久化到到数据库
     * @param actionRecord
     * @return
     */
    void savaToDataBase(ActionRecord actionRecord);

    ActionRecord getFormDataBase(Long userId);

}
