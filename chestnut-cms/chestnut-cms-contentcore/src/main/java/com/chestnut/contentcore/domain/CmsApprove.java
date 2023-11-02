package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName(value = CmsApprove.TABLE_NAME,autoResultMap = true)
public class CmsApprove extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_approve";

    /**
     * 流程主键
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 流程名称
     */
    private String approveName;

    /**
     * 流程级别
     */
    private Integer approveLevel;

    /**
     * 状态（0：启用1：冻结）
     */
    private Integer status;

    /**
     * 类型（0：审批后立即发布1：审批后待发布）
     */
    private Integer type;

    @TableField(exist = false)
    private String remark;

}
