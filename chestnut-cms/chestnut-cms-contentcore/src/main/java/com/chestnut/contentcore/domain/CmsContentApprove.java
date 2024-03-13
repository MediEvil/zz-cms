package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = CmsContentApprove.TABLE_NAME,autoResultMap = true)
public class CmsContentApprove extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_content_approve";

    /**
     * 主键
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 内容ID
     */
    private Long contentId;

    /**
     * 流程主键
     */
    private Long approveId;

    /**
     * 处理状态（0：正在处理1：已退回2：申请退回3：处理完毕）
     */
    private Integer processStatus;

    /**
     * 处理结果（0：同意1：不同意）
     */
    private Integer processResult;

    /**
     * 驳回原因
     */
    private String remark;

    /**
     * 乐观锁
     */
    @Version
    private Integer version;

    /**
     * 当前审批详情ID
     */
    private Long lastHistoryId;

}
