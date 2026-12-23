package com.bilike.common.utils;

import org.roaringbitmap.RoaringBitmap;

import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * RoaringBitmap 位图序列化与集合运算工具。
 */
public class RoaringBitmapUtil {

    // 序列化 RoaringBitmap 为字节数组
    /**
     * 将位图对象序列化为字节数组。
     *
     * @param bitmap 位图
     * @return byte[]对象
     */
    public static byte[] serialize(RoaringBitmap bitmap) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        bitmap.serialize(dataOutputStream);
        dataOutputStream.close();
        return byteArrayOutputStream.toByteArray();
    }

    // 从字节数组反序列化为 RoaringBitmap
    /**
     * 将字节数组反序列化为位图对象。
     *
     * @param data 响应数据
     * @return 位图对象
     */
    public static RoaringBitmap deserialize(byte[] data) throws IOException {
        RoaringBitmap bitmap = new RoaringBitmap();
        try (DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(data))) {
            bitmap.deserialize(dataInputStream);
        }
        return bitmap;
    }
}
