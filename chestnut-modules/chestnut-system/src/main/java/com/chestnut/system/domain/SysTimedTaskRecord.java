package com.chestnut.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName(value = SysTimedTaskRecord.TABLE_NAME, autoResultMap = true)
public class SysTimedTaskRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = "sys_timed_task_record";
    /**
     * 定时任务主键
     */
    private Long id;

    /**
     * 文章id
     */
    private Long contentId;

    /**
     * 文章标题
     */
    private String contentTitle;

    /**
     * 栏目id
     */
    private Long catalogId;

    /**
     * 栏目名称
     */
    private String catalogName;

    /**
     * 站点id
     */
    private Long siteId;

    /**
     * 站点名称
     */
    private String siteName;

    /**
     * 生成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generationTime;

    /**
     * 内容状态(0 进行中 1 失败 2 成功)
     */
    private String status;

    /**
     * 逻辑删除
     */
    private Long deleted;

    /**
     * 储存类型(0 文章 1 栏目 2 站点)
     */
    private String type;

}
