package com.bilike.web.service;

import com.bilike.model.entity.UserActionRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.web.cache.ActionRecord;

/**
 * 服务类。
 */
public interface UserActionRecordsService extends IService<UserActionRecord> {

    /**
     * 将行为记录持久化到数据库。
     *
     * @param actionRecord 用户行为记录
     */
    void savaToDataBase(ActionRecord actionRecord);

    /**
     * 从数据库加载用户行为记录。
     *
     * @param userId 用户 ID
     * @return 行为对象
     */
    ActionRecord getFormDataBase(Long userId);

}
