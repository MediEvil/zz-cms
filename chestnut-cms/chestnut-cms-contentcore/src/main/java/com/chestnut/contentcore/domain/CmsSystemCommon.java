package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@TableName(value = CmsSystemCommon.TABLE_NAME, autoResultMap = true)
public class CmsSystemCommon extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_system_common";

    /**
     * 流程主键
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 键
     */
    private String commonKey;

    /**
     * 值
     */
    private String value;


    @TableField(exist = false)
    private String remark;

}
