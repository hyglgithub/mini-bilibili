package com.bilike.common.utils;


import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于 FFmpeg 的视频转码工具。
 */
public class Mp4VideoUtil extends VideoUtil {

    /**
     * FFmpeg 可执行文件路径
     */
    String ffmpeg_path;
    /**
     * 源视频文件路径
     */
    String video_path;
    /**
     * 输出 MP4 文件名
     */
    String mp4_name;
    /**
     * 输出目录路径
     */
    String mp4folder_path;
    /**
     * 根据 FFmpeg 路径与视频文件信息构造转码工具。
     *
     * @param ffmpeg_path FFmpeg 可执行文件路径
     * @param video_path 源视频文件路径
     * @param mp4_name 输出 MP4 文件名
     * @param mp4folder_path 输出目录路径
     */
    public Mp4VideoUtil(String ffmpeg_path, String video_path, String mp4_name, String mp4folder_path){
        super(ffmpeg_path);
        this.ffmpeg_path = ffmpeg_path;
        this.video_path = video_path;
        this.mp4_name = mp4_name;
        this.mp4folder_path = mp4folder_path;
    }
    // 清除已生成的mp4
    /**
     * 清理已生成的 MP4 文件。
     *
     * @param mp4_path mp4 path
     */
    private void clear_mp4(String mp4_path){
        // 删除原来已经生成的m3u8及ts文件
        File mp4File = new File(mp4_path);
        if(mp4File.exists() && mp4File.isFile()){
            mp4File.delete();
        }
    }
    /**
     * 调用 FFmpeg 将视频转码生成 MP4 文件。
     *
     * @return 字符串结果
     */
    public String generateMp4(){
        // 清除已生成的mp4
        clear_mp4(mp4folder_path);
        /*
        ffmpeg.exe -i  lucene.avi -c:v libx264 -s 1280x720 -pix_fmt yuv420p -b:a 63k -b:v 753k -r 18 .\lucene.mp4
         */
        List<String> commend = new ArrayList<>();
        commend.add(ffmpeg_path);
        commend.add("-i");
        commend.add(video_path);
        commend.add("-c:v");
        commend.add("libx264");
        commend.add("-y");// 覆盖输出文件
        commend.add("-s");
        commend.add("1280x720");
        commend.add("-pix_fmt");
        commend.add("yuv420p");
        commend.add("-b:a");
        commend.add("63k");
        commend.add("-b:v");
        commend.add("753k");
        commend.add("-r");
        commend.add("18");
        commend.add(mp4folder_path);
        String outstring = null;
        try {
            ProcessBuilder builder = new ProcessBuilder();
            builder.command(commend);
            // 将标准输入流和错误输入流合并，通过标准输入流程读取信息
            builder.redirectErrorStream(true);
            Process p = builder.start();
            outstring = waitFor(p);

        } catch (Exception ex) {

            ex.printStackTrace();

        }
        Boolean check_video_time = this.check_video_time(video_path, mp4folder_path);
        if(!check_video_time){
            return outstring;
        }else{
            return "success";
        }
    }

    /**
     * 启动 BiLike 应用。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) throws IOException {

// 将标准输入流和错误输入流合并，通过标准输入流程读取信息

        // ffmpeg的路径
        String ffmpeg_path = "D:\\develop\\ffmpeg-6.0-essentials_build\\bin\\ffmpeg.exe";
        // 源avi视频的路径
        String video_path = "E:\\Download\\FileSamples\\AVI\\sample_1280x720.avi";
        // 转换后mp4文件的名称
        File mp4_file = File.createTempFile("minio", ".merge");
        String mp4_name = mp4_file.getName();
        // 转换后mp4文件的路径
        String mp4_path = mp4_file.getParent();

        // 创建工具类对象
        Mp4VideoUtil videoUtil = new Mp4VideoUtil(ffmpeg_path,video_path,mp4_name,mp4_path);
        // 开始视频转换，成功将返回success
        String s = videoUtil.generateMp4();


        System.out.println(mp4_path);
        System.out.println(mp4_name);
        System.out.println(mp4_file);
        System.out.println(s);
    }
}