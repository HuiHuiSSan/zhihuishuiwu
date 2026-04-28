package org.jeecg.modules.inspection.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Timer;
import java.util.TimerTask;

@Component
@Slf4j
public class SnailJobTemplate {

    /**
     * 创建延时任务
     *
     * @param taskType 任务类型标识
     * @param taskId   关联任务ID
     * @param delayMillis 延时时间（毫秒）
     * @param callback 任务回调方法
     */
    public void delayTask(String taskType, String taskId, long delayMillis, Runnable callback) {
        // 使用定时任务框架创建延时任务
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                callback.run();
            }
        }, delayMillis);
        log.info("延时任务创建成功，任务类型: {}, 任务ID: {}, 延时时间: {}ms", taskType, taskId, delayMillis);
    }
}
