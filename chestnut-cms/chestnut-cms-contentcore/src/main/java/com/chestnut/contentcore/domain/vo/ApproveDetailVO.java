package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ApproveDetailVO {

    /**
     * 流程ID
     */
    private Long id;

    /**
     * 流程名称
     */
    private String approveName;

    /**
     * 节点集合
     */
    private List<ApproveNodeVO> nodeList;

}
