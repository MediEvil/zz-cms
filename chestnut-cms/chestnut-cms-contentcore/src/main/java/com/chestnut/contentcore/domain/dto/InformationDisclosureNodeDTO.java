package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InformationDisclosureNodeDTO extends BaseDTO {

    private Long id;

    /**
     * 父级ID
     */
    @NotNull
    private Long parentId;

    /**
     * 节点名称
     */
    @NotNull
    private String nodeName;

    /**
     * 机构简称
     */
    private String agencyShortName;

    /**
     * 地区编码
     */
    @NotNull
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

}
