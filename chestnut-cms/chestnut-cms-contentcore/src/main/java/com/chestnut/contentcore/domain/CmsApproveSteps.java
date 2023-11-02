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
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = CmsApproveSteps.TABLE_NAME,autoResultMap = true)
public class CmsApproveSteps extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_approve_steps";

    /**
     * 主键
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 关联流程表主键
     */
    private Long approveId;

    /**
     * 类型（0：用户1：角色）
     */
    private Integer objectType;

    /**
     * 对象ID（用户ID或角色ID）
     */
    private Long objectId;

    /**
     * 对象流程级别
     */
    private Integer objectLevel;


    @TableField(exist = false)
    private String remark;
}
