package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = FileDownloadRecord.TABLE_NAME, autoResultMap = true)
public class FileDownloadRecord extends BaseEntity {

    public static final String TABLE_NAME = "cms_file_download_record";
    private Long id;
    private Long resourceId;
    private String fileName;
    private String ip;
}
