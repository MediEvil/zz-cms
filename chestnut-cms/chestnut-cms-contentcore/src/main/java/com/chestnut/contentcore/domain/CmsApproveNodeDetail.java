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

/**
 * 审核节点关联站点或者栏目详情表
 *
 * @TableName cms_approve_node_detail
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = CmsApproveNodeDetail.TABLE_NAME, autoResultMap = true)
public class CmsApproveNodeDetail extends BaseEntity {

    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = "cms_approve_node_detail";

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 节点ID
     */
    private Long nodeId;

    /**
     * 栏目Id
     */
    private Long catalogId;

    /**
     * 节点关联对象类型（0：用户1：角色）
     */
    private Integer objectType;

    /**
     * 节点关联对象ID
     */
    private Long objectId;

    /**
     * 允许修改（Y：允许N：不允许）
     */
    private String editFlag;

    /**
     * 同机构（Y：允许N：不允许）
     */
    private String sameDeptFlag;

    @TableField(exist = false)
    private String remark;
}