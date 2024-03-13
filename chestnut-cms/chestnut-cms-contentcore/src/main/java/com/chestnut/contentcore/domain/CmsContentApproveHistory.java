package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
@TableName(value = CmsContentApproveHistory.TABLE_NAME,autoResultMap = true)
public class CmsContentApproveHistory extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_content_approve_history";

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
     * 内容审批ID
     */
    private Long contentApproveId;

    /**
     * 允许审核用户ID集（逗号分隔）
     */
    private String canApproveUser;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 审批层级
     */
    private Integer approveLevel;

    /**
     * 用户审批操作（0：申请1：退回2：通过3：终止4：重新申请）
     */
    private Integer approveOperate;

    /**
     * 备注
     */
    private String remark;
}
