package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InformationDisclosureBasicSettingDTO extends BaseDTO {

    /**
     * 主键
     */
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

}
