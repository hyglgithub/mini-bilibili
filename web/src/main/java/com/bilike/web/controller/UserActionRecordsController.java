package com.bilike.web.controller;


import com.bilike.common.utils.Result;
import com.bilike.model.entity.UserActionRecord;
import com.bilike.web.cache.ActionRecord;
import com.bilike.web.mapper.UserActionRecordsMapper;
import com.bilike.web.service.UserActionRecordsService;
import com.google.common.cache.LoadingCache;
import org.roaringbitmap.RoaringBitmap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * 前端控制器。
 */
@RestController
@Validated
@RequestMapping("/api/v1/user-action-records")
public class UserActionRecordsController {

    /**
     * 缓存
     */
    @Autowired
    private LoadingCache<Long, ActionRecord> guavaCache;

    /**
     * 注入的用户行为Records服务
     */
    @Autowired
    private UserActionRecordsService userActionRecordsService;

    /**
     * 注入的用户行为Records数据访问
     */
    @Autowired
    private UserActionRecordsMapper userActionRecordsMapper;

    /**
     * 测试缓存读取与命中。
     *
     * @param userId 用户 ID
     * @return 统一响应结果
     */
    @GetMapping("/{userId}")
    public Result testCache(@PathVariable Long userId) throws ExecutionException {
        ActionRecord actionRecord = guavaCache.get(userId);
        return Result.ok();
    }


    /**
     * 测试缓存写入。
     *
     * @param userId 用户 ID
     * @return 统一响应结果
     */
    @GetMapping("/add/{userId}")
    public Result testAddCache(@PathVariable Long userId) throws ExecutionException {
        // 创建一个 RoaringBitmap
        RoaringBitmap bitmap = new RoaringBitmap();

        // 向 RoaringBitmap 中添加 1 万个值
        for (int i = 1; i <= 10000; i++) {
            bitmap.add(i);
        }
        // 序列化 RoaringBitmap
        byte[] array = new byte[bitmap.serializedSizeInBytes()];
        bitmap.serialize(ByteBuffer.wrap(array));

        UserActionRecord userActionRecord = new UserActionRecord();
        userActionRecord.setUserId(userId);
        userActionRecord.setActionType((byte) 1);
        userActionRecord.setActionData(array);
        userActionRecordsMapper.saveRoaringBitmap(userActionRecord);


        List<UserActionRecord> userRecords = userActionRecordsMapper.getUserRecords(userId);
        for (UserActionRecord userRecord : userRecords) {
            RoaringBitmap deserialize = deserialize(userRecord.getActionData());
            System.out.println(deserialize);
        }
        return Result.ok();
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
            e.printStackTrace();
        }
        return bitmap;
    }


}
