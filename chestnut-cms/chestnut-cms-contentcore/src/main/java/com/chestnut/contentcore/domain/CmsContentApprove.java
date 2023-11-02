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

import java.util.Date;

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
     * 审批状态（0：未提交1：审批通过2：审批驳回）
     */
    private Integer status;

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
     * 当前阶段
     */
    private Integer approveStep;

}
