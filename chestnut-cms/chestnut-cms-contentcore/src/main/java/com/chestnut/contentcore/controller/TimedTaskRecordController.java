package com.chestnut.contentcore.controller;

import com.chestnut.common.domain.R;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.contentcore.ContentCoreConsts;
import com.chestnut.contentcore.util.ContentTaskManager;
import com.chestnut.system.domain.SysTimedTaskRecord;
import com.chestnut.system.enums.TimeTaskRecordStatus;
import com.chestnut.system.service.ISysTimedTaskRecordService;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cms/timedTaskRecord")
@RequiredArgsConstructor
public class TimedTaskRecordController extends BaseRestController {
    private final ContentTaskManager taskManager;
    private final ISysTimedTaskRecordService timedTaskRecordService;

    /**
     * 删除定时任务
     *
     * @param ids
     * @return
     */
    @PostMapping("/deleteByIds")
    public R<?> offline(@RequestBody @NotEmpty List<Long> ids) {
        if (!ids.isEmpty()) {
            List<SysTimedTaskRecord> list = timedTaskRecordService.lambdaQuery()
                    .in(SysTimedTaskRecord::getId, ids)
                    .list();
            for (SysTimedTaskRecord sysTimedTaskRecord : list) {
                taskManager.cancelTask(sysTimedTaskRecord.getContentId());
            }
            timedTaskRecordService.deleteByIds(ids);

        }
        return R.ok();
    }

    /**
     * 清空任务包括失败任务
     *
     * @return
     */
    @GetMapping("/clearTask")
    public R<?> inProgressListSize() {
        String siteId = ServletUtils.getHeader(ServletUtils.getRequest(), ContentCoreConsts.Header_CurrentSite);
        //查询出当前站点的发布log
        List<SysTimedTaskRecord> allRecords = timedTaskRecordService.lambdaQuery()
                .eq(SysTimedTaskRecord::getSiteId, Long.valueOf(siteId))
                .list();
        List<SysTimedTaskRecord> inProgressRecords = new ArrayList<>();
        List<SysTimedTaskRecord> failRecords = new ArrayList<>();
        for (SysTimedTaskRecord record : allRecords) {
            if (TimeTaskRecordStatus.IN_PROGRESS.equals(record.getStatus())) {
                // 处理发布中log逻辑
                taskManager.cancelTask(record.getContentId());
                inProgressRecords.add(record);
            }
            else if (TimeTaskRecordStatus.FAIL.equals(record.getStatus())) {
                failRecords.add(record);
            }
        }

        if (!inProgressRecords.isEmpty()) {
            // 物理删除发布中的log
            List<Long> inProgressIds = inProgressRecords.stream()
                    .map(SysTimedTaskRecord::getId)
                    .collect(Collectors.toList());
            timedTaskRecordService.deleteByIds(inProgressIds);
        }

        if (!failRecords.isEmpty()) {
            // 逻辑删除发布失败的log
            timedTaskRecordService.removeBatchByIds(failRecords);
        }

        return R.ok(taskManager.scheduledTasksList());
    }

    /**
     * 发布任务
     *
     * @return
     */
    @GetMapping("/List")
    public R<?> inProgressList(@RequestParam(name = "remake", defaultValue = "") String remake, @RequestParam(name = "isInProgress", defaultValue = "false") Boolean isInProgress) {
        if (taskManager.scheduledTasksIsEmpty()) {
            //如果没有定时任务就清空进行中的定时任务(启动项目的时候应该清空日志表的正在进行的定时任务)
            List<Long> collect = timedTaskRecordService.lambdaQuery()
                    .eq(SysTimedTaskRecord::getStatus, TimeTaskRecordStatus.IN_PROGRESS)
                    .list()
                    .stream()
                    .map(SysTimedTaskRecord::getId)
                    .collect(Collectors.toList());
            if (!collect.isEmpty()) {
                timedTaskRecordService.deleteByIds(collect);
            }
        }
        String siteId = ServletUtils.getHeader(ServletUtils.getRequest(), ContentCoreConsts.Header_CurrentSite);
        List<SysTimedTaskRecord> list = timedTaskRecordService.lambdaQuery()
                .eq(SysTimedTaskRecord::getSiteId, Long.valueOf(siteId))
                .eq(isInProgress, SysTimedTaskRecord::getStatus, TimeTaskRecordStatus.IN_PROGRESS)
                .eq(!isInProgress, SysTimedTaskRecord::getStatus, TimeTaskRecordStatus.FAIL)
                .like(!remake.isEmpty(), SysTimedTaskRecord::getRemark, remake)
                .list();
        return this.bindDataTable(list);
    }

    /**
     * 失败的发布任务
     *
     * @return
     */
    @GetMapping("/failedList")
    public R<?> failedList() {
        String siteId = ServletUtils.getHeader(ServletUtils.getRequest(), ContentCoreConsts.Header_CurrentSite);
        List<SysTimedTaskRecord> list = timedTaskRecordService.lambdaQuery()
                .eq(SysTimedTaskRecord::getSiteId, Long.valueOf(siteId))
                .eq(SysTimedTaskRecord::getStatus, TimeTaskRecordStatus.FAIL)
                .list();
        return this.bindDataTable(list);
    }

}
