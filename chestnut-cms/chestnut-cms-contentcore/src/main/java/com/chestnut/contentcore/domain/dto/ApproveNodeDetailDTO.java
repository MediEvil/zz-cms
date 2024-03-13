package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ApproveNodeDetailDTO extends BaseDTO {

    /**
     * 节点ID
     */
    private Long nodeId;

    private List<ApproveNodeObjectDTO> approveNodeObjectDTOList;

    /**
     * 允许修改（Y：允许N：不允许）
     */
    private String editFlag;

    /**
     * 同部门（Y：允许N：不允许）
     */
    private String sameDeptFlag;

}
