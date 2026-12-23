package com.bilike.web;

import com.bilike.common.utils.ModerationUtil;
import com.bilike.web.service.MediaFileProcessService;
import com.bilike.web.service.MediaFileService;
import com.bilike.web.service.VideoHotnessService;
import com.bilike.web.task.HotVideoScheduler;
import com.bilike.web.task.MediaTask;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TaskBehaviorTest 组件。
 */
class TaskBehaviorTest {

    @Test
    /**
     * 验证定时任务受启用开关控制。
     */
    void tasksAreGuardedByEnableSwitch() throws NoSuchFieldException {
        assertArrayEquals(new String[]{"bili.task.enabled"},
                MediaTask.class.getAnnotation(ConditionalOnProperty.class).name());
        assertEquals("true",
                MediaTask.class.getAnnotation(ConditionalOnProperty.class).havingValue());
        assertArrayEquals(new String[]{"bili.task.enabled"},
                HotVideoScheduler.class.getAnnotation(ConditionalOnProperty.class).name());
    }

    @Test
    /**
     * 验证 FFmpeg 缺失时跳过转码任务。
     */
    void mediaTaskSkipsTranscodingWhenFfmpegIsAbsent() {
        AtomicInteger processCalls = new AtomicInteger();
        MediaFileProcessService processService = (MediaFileProcessService) Proxy.newProxyInstance(
                MediaFileProcessService.class.getClassLoader(),
                new Class<?>[]{MediaFileProcessService.class},
                (p, m, a) -> {
                    processCalls.incrementAndGet();
                    return null;
                });
        MediaFileService mediaService = (MediaFileService) Proxy.newProxyInstance(
                MediaFileService.class.getClassLoader(),
                new Class<?>[]{MediaFileService.class},
                (p, m, a) -> "getMediaToBeModerationList".equals(m.getName()) ? List.of() : null);

        MediaTask task = new MediaTask();
        ReflectionTestUtils.setField(task, "mediaFileProcessService", processService);
        ReflectionTestUtils.setField(task, "mediaFileService", mediaService);
        ReflectionTestUtils.setField(task, "moderationUtil", new ModerationUtil());
        ReflectionTestUtils.setField(task, "ffmpegPath", "");

        task.videoJobHandler0();
        task.videoJobHandler1();
        task.videoJobHandler2();
        assertEquals(0, processCalls.get(), "no transcoding work when ffmpeg is unconfigured");
    }

    @Test
    /**
     * 热门视频调度器。
     */
    void hotVideoSchedulerDelegatesToHotnessService() {
        AtomicInteger calls = new AtomicInteger();
        VideoHotnessService service = new VideoHotnessService() {
            /**
             * 批量更新全部视频热度。
             */
            @Override
            public void updateAllVideosHotness() {
                calls.incrementAndGet();
            }
        };
        HotVideoScheduler scheduler = new HotVideoScheduler();
        ReflectionTestUtils.setField(scheduler, "videoHotnessService", service);
        scheduler.updateHotVideos();
        assertEquals(1, calls.get());
    }
}
