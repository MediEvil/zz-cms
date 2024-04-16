package com.chestnut.contentcore.domain;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Data;

/**
 * 信息公开主题公开表
 *
 * @TableName cms_information_disclosure_theme_classification
 */
@TableName(value = "cms_information_disclosure_theme_classification")
@Data
public class CmsInformationDisclosureThemeClassification extends BaseEntity {
    /**
     * 主键
     */
    @TableId
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 主题分类名称
     */
    private String themeName;

    /**
     * 主题分类编码
     */
    private String themeCode;

    /**
     * 源分类编码
     */
    private String sourceThemeCode;

    /**
     * 按成文日期排序（0：倒序1：正序）
     */
    private Integer writtenDateSort;

    @TableField(exist = false)
    private String parentName;


    private static final long serialVersionUID = 1L;
}