package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveNodeObjectDTO extends BaseDTO {

    /**
     * 节点ID
     */
    private Long nodeId;

    /**
     * 对象类型（0：用户1：角色）
     */
    private Integer objectType;

    /**
     * 对象ID
     */
    private Long objectId;

    /**
     * 允许修改（Y：允许N：不允许）
     */
    private String editFlag;

    /**
     * 同部门（Y：允许N：不允许）
     */
    private String sameDeptFlag;

}
