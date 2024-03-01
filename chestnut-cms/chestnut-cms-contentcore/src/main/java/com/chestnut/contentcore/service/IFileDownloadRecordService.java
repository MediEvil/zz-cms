package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.FileDownloadRecord;

public interface IFileDownloadRecordService extends IService<FileDownloadRecord> {
    /**
     * 插入文件下载记录
     *
     * @param
     * @return
     */
    void addFileDownloadRecord(FileDownloadRecord fileDownloadRecord);
}
