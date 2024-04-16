package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InformationDisclosurePublishAgencyDTO extends BaseDTO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 机构名称
     */
    @NotNull
    private String agencyName;

    /**
     * 机构简称
     */
    @NotNull
    private String agencyAbbreviation;

    /**
     * 机构代码
     */
    @NotNull
    private String agencyCode;

    /**
     * 组织机构代码
     */
    @NotNull
    private String organizationAgencyCode;

}
