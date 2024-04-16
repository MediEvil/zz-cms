package com.chestnut.contentcore.domain;


import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Data;

/**
 * 信息公开样式
 *
 * @TableName cms_information_disclosure_style
 */
@TableName(value = "cms_information_disclosure_style")
@Data
public class CmsInformationDisclosureStyle extends BaseEntity {
    /**
     * 主键
     */
    @TableId
    private Long id;

    /**
     * 文章标签样式设置
     */
    private String contentLabelStyle;

    private static final long serialVersionUID = 1L;
}