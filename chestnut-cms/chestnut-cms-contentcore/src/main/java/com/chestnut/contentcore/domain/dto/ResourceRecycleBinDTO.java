package com.chestnut.contentcore.domain.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRecycleBinDTO {
    /**
     * 资源类型ID
     */
    private Long resourceClassificationId;
    /**
     * 操作类型
     */
    private Integer type;

}
