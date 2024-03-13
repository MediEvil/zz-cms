package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
public class ContentApproveDTO extends BaseDTO {

    private Long contentApproveId;

    private Integer approveLevel;

    private String finalApproveFlag;

    private Integer approveOperate;

    private Integer terminateOperate;

    private Integer returnTo;

    private List<Long> userIds;

    private String remark;

}
