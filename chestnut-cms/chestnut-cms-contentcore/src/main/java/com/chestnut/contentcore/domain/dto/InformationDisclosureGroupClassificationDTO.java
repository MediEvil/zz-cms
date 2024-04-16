package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InformationDisclosureGroupClassificationDTO extends BaseDTO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 组配分类名称
     */
    @NotNull
    private String classifyName;

    /**
     * 组配分类编码
     */
    @NotNull
    private String classifyCode;

    /**
     * 源分类编码
     */
    private String sourceClassifyCode;

    /**
     * 文件类型
     */
    @NotNull
    private String fileType;

    /**
     * 该组配排序方式（0：索引库默认1：成文日期2：显示时间3：信息顺序号）
     */
    @NotNull
    private Integer classifySortOrder;

}
