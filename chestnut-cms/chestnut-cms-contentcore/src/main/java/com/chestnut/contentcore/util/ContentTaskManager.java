package com.chestnut.contentcore.util;


import com.chestnut.system.domain.SysTimedTaskRecord;
import com.chestnut.system.enums.TimeTaskRecordStatus;
import com.chestnut.system.service.ISysTimedTaskRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class ContentTaskManager {
    @Resource
    private ISysTimedTaskRecordService timedTaskRecordService;
    private final ScheduledExecutorService executorService;
    private static final Map<Long, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    public ContentTaskManager() {
        executorService = Executors.newScheduledThreadPool(10); // 创建线程池
    }

    public int scheduledTasksList() {
        return scheduledTasks.size();
    }

    public boolean scheduledTasksIsEmpty() {
        return scheduledTasks.isEmpty();
    }

    // 提交延时任务
    public void scheduleDelayedTask(Long contentId, Runnable task, LocalDateTime onlineDate) {
        long delay = ChronoUnit.MILLIS.between(LocalDateTime.now(), onlineDate);

        // 如果已经存在相同 contentId 的延迟任务，则取消旧任务
        ScheduledFuture<?> oldTask = scheduledTasks.get(contentId);
        if (oldTask != null && !oldTask.isDone()) {
            oldTask.cancel(true); // 取消旧任务
        }
        System.out.println(scheduledTasks.size());
        // 创建并调度新的延时任务
        ScheduledFuture<?> scheduledTask = executorService.schedule(task, delay, TimeUnit.MILLISECONDS);
        // 将新的延迟任务加入到任务映射中
        scheduledTasks.put(contentId, scheduledTask);


    }

    // 取消指定contentId的任务
    public void cancelTask(Long contentId) {
        ScheduledFuture<?> scheduledTask = scheduledTasks.remove(contentId);
        if (scheduledTask != null) {
            boolean cancelled = scheduledTask.cancel(true); // 取消任务并尝试中断正在执行的任务
            if (cancelled) {
                //任务已取消
                List<Long> collect = timedTaskRecordService.lambdaQuery()
                        .eq(SysTimedTaskRecord::getContentId, contentId)
                        .eq(SysTimedTaskRecord::getStatus, TimeTaskRecordStatus.IN_PROGRESS)
                        .list().stream()
                        .map(SysTimedTaskRecord::getId)
                        .collect(Collectors.toList());
                if (!collect.isEmpty()) {
                    timedTaskRecordService.deleteByIds(collect);
                }
            }
        }
    }

    // 关闭线程池
    public void shutdown() {
        executorService.shutdown();
    }
}
