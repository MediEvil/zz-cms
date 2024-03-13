package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.enums.ApproveNodeType;
import com.chestnut.system.fixed.dict.YesOrNo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = CmsApproveNode.TABLE_NAME, autoResultMap = true)
public class CmsApproveNode extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 7056223365863405954L;

    public static final String TABLE_NAME = "cms_approve_node";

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
     * 节点名称
     */
    private String nodeName;

    /**
     * 节点级别
     */
    private Integer nodeLevel;

    /**
     * 节点类型（0：开始节点1：审核节点2：结束节点）
     */
    private Integer nodeType;

    /**
     * 节点通过操作（Y：允许N：不允许）
     */
    private String passOpe;

    /**
     * 节点退回操作（Y：允许N：不允许）
     */
    private String sendBackOpe;

    /**
     * 节点终止操作（Y：允许N：不允许）
     */
    private String terminateOpe;

    @TableField(exist = false)
    private String remark;

    public static CmsApproveNode beginNode(Long approveId, String updateBy) {
        CmsApproveNode cmsApproveNode = new CmsApproveNode();
        cmsApproveNode.setId(IdUtils.getSnowflakeId());
        cmsApproveNode.setApproveId(approveId);
        cmsApproveNode.setNodeName(ApproveNodeType.BEGIN.getLabel());
        cmsApproveNode.setNodeType(ApproveNodeType.BEGIN.getValue());
        cmsApproveNode.setNodeLevel(0);
        cmsApproveNode.setPassOpe(YesOrNo.NO);
        cmsApproveNode.setSendBackOpe(YesOrNo.NO);
        cmsApproveNode.setTerminateOpe(YesOrNo.NO);
        cmsApproveNode.setUpdateBy(updateBy);
        cmsApproveNode.setUpdateTime(LocalDateTime.now());
        return cmsApproveNode;
    }

    public static CmsApproveNode endNode(Long approveId, String updateBy) {
        CmsApproveNode cmsApproveNode = new CmsApproveNode();
        cmsApproveNode.setId(IdUtils.getSnowflakeId());
        cmsApproveNode.setApproveId(approveId);
        cmsApproveNode.setNodeName(ApproveNodeType.END.getLabel());
        cmsApproveNode.setNodeLevel(1);
        cmsApproveNode.setNodeType(ApproveNodeType.END.getValue());
        cmsApproveNode.setPassOpe(YesOrNo.NO);
        cmsApproveNode.setSendBackOpe(YesOrNo.NO);
        cmsApproveNode.setTerminateOpe(YesOrNo.NO);
        cmsApproveNode.setUpdateBy(updateBy);
        cmsApproveNode.setUpdateTime(LocalDateTime.now());
        return cmsApproveNode;
    }

}
