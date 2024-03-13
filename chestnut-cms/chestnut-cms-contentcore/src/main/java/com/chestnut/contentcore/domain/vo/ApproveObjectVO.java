package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveObjectVO {

    /**
     * 对象ID
     */
    private Long objectId;

    /**
     * 对象类型（0：用户1：角色）
     */
    private Integer objectType;

    /**
     * 对象名称
     */
    private String objectName;

}
