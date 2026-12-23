package com.bilike.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.entity.UserActionRecord;
import com.bilike.web.cache.ActionRecord;
import com.bilike.web.mapper.UserActionRecordsMapper;
import com.bilike.web.service.UserActionRecordsService;
import org.roaringbitmap.RoaringBitmap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 服务实现类。
 */
@Service
public class UserActionRecordsServiceImpl extends ServiceImpl<UserActionRecordsMapper, UserActionRecord> implements UserActionRecordsService {

    /**
     * 用户行为Records数据访问接口
     */
    @Autowired
    private UserActionRecordsMapper userActionRecordsMapper;

    /**
     * 将行为记录持久化到数据库。
     *
     * @param actionRecord 用户行为记录
     */
    @Override
    public void savaToDataBase(ActionRecord actionRecord) {
        // 获取用户id
        Long userId = actionRecord.getId();
        // 遍历序列化存入数据库
        Map<Byte, RoaringBitmap> actionBitmaps = actionRecord.getActionBitmaps();
        actionBitmaps.forEach((key, value) -> {
            // 查询是否存在
            LambdaQueryWrapper<UserActionRecord> wrapper = new LambdaQueryWrapper<UserActionRecord>()
                    .eq(UserActionRecord::getUserId, userId)
                    .eq(UserActionRecord::getActionType, key);
            long count = count(wrapper);

            if (count > 0) {
                // 更新数据
                LambdaUpdateWrapper<UserActionRecord> updateWrapper = new LambdaUpdateWrapper<UserActionRecord>()
                        .eq(UserActionRecord::getUserId, userId)
                        .eq(UserActionRecord::getActionType, key)
                        .set(UserActionRecord::getActionData, serialize(value));
                update(updateWrapper);
            } else {
                // 新增数据
                UserActionRecord record = new UserActionRecord();
                record.setId(userId);
                record.setActionType(key);
                record.setActionData(serialize(value));
                save(record);
            }
        });
    }

    /**
     * 从数据库加载用户行为记录。
     *
     * @param userId 用户 ID
     * @return 行为对象
     */
    @Override
    public ActionRecord getFormDataBase(Long userId) {
        List<UserActionRecord> list = userActionRecordsMapper.getUserRecords(userId); // 查不出来

        List<UserActionRecord> userRecords = userActionRecordsMapper.getUserRecords(userId); // 查的出来

        System.out.println("一切正常");

        if (list.isEmpty()) {
            // 没有数据
            return new ActionRecord(userId);
        }
        // 解析数据
        Map<Byte, RoaringBitmap> map = new HashMap<>();
        for (UserActionRecord userActionRecord : list) {
            RoaringBitmap bitmap = deserialize(userActionRecord.getActionData());
            map.put(userActionRecord.getActionType(), bitmap);
         }
        // 返回数据
        ActionRecord actionRecord = new ActionRecord(userId);
        actionRecord.setActionBitmaps(map);
        return actionRecord;
    }


    // 序列化操作记录为字节数组
    /**
     * 将位图对象序列化为字节数组。
     *
     * @param bitmap 位图
     * @return byte[]对象
     */
    public byte[] serialize(RoaringBitmap bitmap) {
        byte[] array = new byte[bitmap.serializedSizeInBytes()];
        bitmap.serialize(ByteBuffer.wrap(array));
        return array;
    }

    /**
     * 将字节数组反序列化为位图对象。
     *
     * @param data 响应数据
     * @return 位图对象
     */
    public RoaringBitmap deserialize(byte[] data) {
        // 反序列化 RoaringBitmap
        RoaringBitmap bitmap = new RoaringBitmap();
        try {
            bitmap.deserialize(ByteBuffer.wrap(data));
        } catch (IOException e) {
            log.error("反序列化 RoaringBitmap出错");
            e.printStackTrace();
        }
        return bitmap;
    }
}
