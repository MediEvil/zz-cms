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
@TableName(value = CmsSiteApprove.TABLE_NAME,autoResultMap = true)
public class CmsSiteApprove extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_site_approve";

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 站点ID
     */
    private Long siteId;

    /**
     * 流程ID
     */
    private Long approveId;


    @TableField(exist = false)
    private String remark;

}
