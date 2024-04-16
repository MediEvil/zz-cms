package com.chestnut.contentcore.domain;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Data;

/**
 * 信息公开节点表
 *
 * @TableName cms_infomation_disclosure_node
 */
@TableName(value = "cms_information_disclosure_node")
@Data
public class CmsInformationDisclosureNode extends BaseEntity {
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
     * 节点名称
     */
    private String nodeName;

    /**
     * 机构简称
     */
    private String agencyShortName;

    /**
     * 地区编码
     */
    private String areaCode;

    /**
     * 源地区编码
     */
    private String sourceAreaCode;

    /**
     * 地址
     */
    private String address;

    /**
     * 邮编
     */
    private String zipCode;

    /**
     * 联系电话
     */
    private String telephone;

    @TableField(exist = false)
    private String parentName;


    private static final long serialVersionUID = 1L;
}