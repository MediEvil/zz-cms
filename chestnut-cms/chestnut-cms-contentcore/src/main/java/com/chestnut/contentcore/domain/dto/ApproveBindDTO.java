package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ApproveBindDTO extends BaseDTO {

    /**
     * 栏目ID
     */
    private Long id;

    /**
     * 流程ID
     */
    private Long approveId;

    /**
     * 节点对象集合
     */
    private List<ApproveNodeObjectDTO> nodeObjectDTOList;

}
