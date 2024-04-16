package com.chestnut.contentcore.domain;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Data;

/**
 * 信息公开组配分类表
 *
 * @TableName cms_information_disclosure_group_classification
 */
@TableName(value = "cms_information_disclosure_group_classification")
@Data
public class CmsInformationDisclosureGroupClassification extends BaseEntity {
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
     * 组配分类名称
     */
    private String classifyName;

    /**
     * 组配分类编码
     */
    private String classifyCode;

    /**
     * 源分类编码
     */
    private String sourceClassifyCode;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 该组配排序方式（0：索引库默认1：成文日期2：显示时间3：信息顺序号）
     */
    private Integer classifySortOrder;

    @TableField(exist = false)
    private String parentName;


    private static final long serialVersionUID = 1L;
}