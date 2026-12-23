package com.bilike.web.cache;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.roaringbitmap.RoaringBitmap;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.KeyStore.Entry;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户行为记录，用于缓存批量写入与位图统计。
 */
@Slf4j
@Data
public class ActionRecord {

    /**
     * 主键 ID
     */
    private Long id; // 例如 用户 ID 或 视频 ID
    /**
     * 行为
     */
    private Map<Byte, RoaringBitmap> actionBitmaps; // 操作类型 -> RoaringBitmap

    /**
     * 根据实体 ID 构造空的用户行为记录。
     *
     * @param id 主键 ID
     */
    public ActionRecord(Long id) {
        this.id = id;
        this.actionBitmaps = new HashMap<>();
    }

    // 记录某个操作的访问
    /**
     * 记录用户行为并写入行为缓存。
     *
     * @param actionType 行为
     * @param dayOffset dayOffset 参数
     */
    public void addAction(Byte actionType, int dayOffset) {
        actionBitmaps.computeIfAbsent(actionType, k -> new RoaringBitmap()).add(dayOffset); // 在指定位置记录该操作
    }

    // 获取某个操作的访问记录
    /**
     * 获取指定用户的行为记录。
     *
     * @param actionType 行为
     * @param dayOffset dayOffset 参数
     * @return 是否执行成功
     */
    public boolean getAction(Byte actionType, int dayOffset) {
        RoaringBitmap bitmap = actionBitmaps.get(actionType);
        if (bitmap != null) {
            return bitmap.contains(dayOffset);
        }
        return false;
    }

    // 取消记录某个操作的访问
    /**
     * 从行为缓存中删除用户行为。
     *
     * @param actionType 行为
     * @param dayOffset dayOffset 参数
     */
    public void delAction(Byte actionType, int dayOffset) {
        RoaringBitmap bitmap = actionBitmaps.get(actionType);
        if (bitmap != null) {
            bitmap.remove(dayOffset);
            if (bitmap.isEmpty()) {
                actionBitmaps.remove(actionType);
            }
        }
    }

    // 序列化操作记录为字节数组
    /**
     * 将位图对象序列化为字节数组。
     *
     * @return 键值映射结果
     */
    public Map<Byte, byte[]> serialize() {
        Map<Byte, byte[]> serializedData = new HashMap<>();
        for (Map.Entry<Byte, RoaringBitmap> entry : actionBitmaps.entrySet()) {
            RoaringBitmap bitmap = entry.getValue();
            byte[] array = new byte[bitmap.serializedSizeInBytes()];
            bitmap.serialize(ByteBuffer.wrap(array));
            serializedData.put(entry.getKey(), array);
        }
        return serializedData;
    }

    // 反序列化方法：从字节数组恢复 ActionRecord 对象
    /**
     * 从字节数组还原对象。
     *
     * @param id 主键 ID
     * @param data 响应数据
     * @return 行为对象
     */
    public static ActionRecord fromByteArray(Long id, Map<Byte, byte[]> data) throws IOException {
        ActionRecord record = new ActionRecord(id);
        for (Map.Entry<Byte, byte[]> entry : data.entrySet()) {
            RoaringBitmap bitmap = new RoaringBitmap();
            try {
                bitmap.deserialize(ByteBuffer.wrap(entry.getValue()));
            } catch (IOException e) {
                throw new IOException("将字节数组序列化为RoaringBitmap失败！", e);
            }
            record.actionBitmaps.put(entry.getKey(), bitmap);
        }
        return record;
    }

   /**
    * 将用户行为写入 RoaringBitmap 位图。
    *
    * @param actionType 行为
    * @param data 响应数据
    * @return 位图对象
    */
   public Map.Entry<Byte, RoaringBitmap> addActionBitmap(Byte actionType, byte[] data) {
       RoaringBitmap bitmap = actionBitmaps.get(actionType);
       if (bitmap == null || bitmap.isEmpty()) {
           bitmap = new RoaringBitmap();
           try {
               bitmap.deserialize(ByteBuffer.wrap(data));
               actionBitmaps.put(actionType, bitmap);
           } catch (IOException e) {
               // 记录异常信息
               log.error("反序列化 RoaringBitmap 失败: " + e.getMessage());
               e.printStackTrace();
               // 返回一个空的 Entry
               return new AbstractMap.SimpleEntry<>(actionType, null);
           }
       }
       return new AbstractMap.SimpleEntry<>(actionType, bitmap);
   }

    // 获取id
    /**
     * 获取主键标识。
     *
     * @return 数值结果
     */
    public Long getId() {
        return id;
    }

    // 获取单个操作记录的 Bitmap
    /**
     * 获取指定标签的用户行为位图。
     *
     * @param actionType 行为
     * @return 位图对象
     */
    public RoaringBitmap getActionBitmap(Byte actionType) {
        return actionBitmaps.get(actionType);
    }

    // 获取操作记录集合
    /**
     * 批量获取用户行为位图。
     *
     * @return 键值映射结果
     */
    public Map<Byte, RoaringBitmap> getActionBitmaps() {
        return actionBitmaps;
    }
}