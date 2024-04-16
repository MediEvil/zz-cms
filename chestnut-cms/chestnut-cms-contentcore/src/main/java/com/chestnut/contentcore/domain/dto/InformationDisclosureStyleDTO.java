package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InformationDisclosureStyleDTO extends BaseDTO {

    private Long id;

    /**
     * 文章标签样式设置
     */
    private String contentLabelStyle;

}
