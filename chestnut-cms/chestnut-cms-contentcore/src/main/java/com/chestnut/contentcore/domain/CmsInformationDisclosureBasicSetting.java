package com.chestnut.contentcore.domain;


import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Data;

/**
 * 信息公开基础设置表
 *
 * @TableName cms_information_disclosure_basic_setting
 */
@TableName(value = "cms_information_disclosure_basic_setting")
@Data
public class CmsInformationDisclosureBasicSetting extends BaseEntity {
    /**
     * 主键
     */
    @TableId
    private Long id;

    /**
     * 组配分类必填
     */
    private String groupClassificationFlag;

    /**
     * 主题分类必填
     */
    private String themeClassificationFlag;

    /**
     * 体裁分类必填
     */
    private String genreClassificationFlag;

    /**
     * 五公开分类必填
     */
    private String fivePublicClassificationFlag;

    /**
     * 项目公开分类必填
     */
    private String projectPublicClassificationFlag;

    /**
     * 有效性必填
     */
    private String validityFlag;

    /**
     * 规范性文件登记号必填
     */
    private String normativeFileCodeFlag;

    /**
     * 站点下所有xxgk信息排序方式（0：索引库默认1：成文日期2：显示时间3：信息顺序号）
     */
    private Integer xxgkSortOrderColumn;

    /**
     * 按成文日期排序（0：倒序1：正序）
     */
    private Integer xxgkSortOrderType;

    /**
     * 及时公开期限
     */
    private Integer disclosureTerm;

    /**
     * 节假日
     */
    private String festivalHoliday;

    /**
     * 作为工作日的周六周日
     */
    private String satSun;

    private static final long serialVersionUID = 1L;
}