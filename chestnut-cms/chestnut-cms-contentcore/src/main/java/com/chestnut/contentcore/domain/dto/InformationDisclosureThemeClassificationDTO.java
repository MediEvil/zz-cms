package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InformationDisclosureThemeClassificationDTO extends BaseDTO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 主题分类名称
     */
    @NotNull
    private String themeName;

    /**
     * 主题分类编码
     */
    @NotNull
    private String themeCode;

    /**
     * 源分类编码
     */
    private String sourceThemeCode;

    /**
     * 按成文日期排序（0：倒序1：正序）
     */
    private Integer writtenDateSort;


    /**
     * 备注
     */
    private String remark;

}
