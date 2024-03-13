package com.chestnut.contentcore.domain.vo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CmsApproveObjectVO {

    private Long objectId;

    private String objectName;

    private Integer objectType;

}
