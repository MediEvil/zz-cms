package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class WaitForApproveDTO extends BaseDTO {

    private String contentName;

    private Long contentApproveId;

    //执行的操作（1：通过，2：驳回）
    private Integer ope;

    private String remark;

    private Integer approveLevel;

    private Integer approveStep;

    private Long contentId;

    private Long catalogId;

    private String contentType;


}
