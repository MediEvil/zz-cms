package com.chestnut.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.system.domain.SysTimedTaskRecord;
import com.chestnut.system.mapper.SysTimedTaskRecordMapper;
import com.chestnut.system.service.ISysTimedTaskRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysTimedTaskRecordServiceImpl extends ServiceImpl<SysTimedTaskRecordMapper, SysTimedTaskRecord> implements ISysTimedTaskRecordService {

    private final SysTimedTaskRecordMapper timedTaskRecordMapper;


    @Override
    public void deleteByIds(List<Long> ids) {
        if (!ids.isEmpty()) {
            this.timedTaskRecordMapper.deleteByIds(ids);
        }
    }

    @Override
    public List<SysTimedTaskRecord> selectFailedTask(Long contentId, Long siteId) {
        List<SysTimedTaskRecord> sysTimedTaskRecords = this.timedTaskRecordMapper.selectFailedTask(contentId, siteId);
        return sysTimedTaskRecords;

    }

    @Override
    public Long recoverById(Long id) {
        return this.timedTaskRecordMapper.recoverById(id);
    }
}
