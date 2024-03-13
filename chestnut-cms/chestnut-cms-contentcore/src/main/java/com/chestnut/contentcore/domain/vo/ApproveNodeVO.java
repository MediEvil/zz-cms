package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ApproveNodeVO {

    /**
     * 节点ID
     */
    private Long id;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 选择修改（Y：允许N：不允许）
     */
    private String editFlag;

    /**
     * 同机构（Y：允许N：不允许）
     */
    private String sameDeptFlag;

    /**
     * 节点对象集合
     */
    private List<ApproveObjectVO> objectList;


}
