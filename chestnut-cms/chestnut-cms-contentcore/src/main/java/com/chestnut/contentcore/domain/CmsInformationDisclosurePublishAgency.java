package com.chestnut.contentcore.domain;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Data;

/**
 * 信息公开发布机构表
 *
 * @TableName cms_information_disclosure_publish_agency
 */
@TableName(value = "cms_information_disclosure_publish_agency")
@Data
public class CmsInformationDisclosurePublishAgency extends BaseEntity {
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
     * 机构名称
     */
    private String agencyName;

    /**
     * 机构简称
     */
    private String agencyAbbreviation;

    /**
     * 机构代码
     */
    private String agencyCode;

    /**
     * 组织机构代码
     */
    private String organizationAgencyCode;

    @TableField(exist = false)
    private String parentName;

    private static final long serialVersionUID = 1L;
}