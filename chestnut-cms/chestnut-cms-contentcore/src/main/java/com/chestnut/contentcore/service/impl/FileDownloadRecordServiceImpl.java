package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.FileDownloadRecord;
import com.chestnut.contentcore.mapper.FileDownloadRecordMapper;
import com.chestnut.contentcore.service.IFileDownloadRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FileDownloadRecordServiceImpl extends ServiceImpl<FileDownloadRecordMapper, FileDownloadRecord> implements IFileDownloadRecordService {
    private final FileDownloadRecordMapper fileDownloadRecordMapper;

    @Override
    public void addFileDownloadRecord(FileDownloadRecord fileDownloadRecord) {

        fileDownloadRecord.setCreateTime(LocalDateTime.now());
        fileDownloadRecordMapper.insert(fileDownloadRecord);

    }
}
