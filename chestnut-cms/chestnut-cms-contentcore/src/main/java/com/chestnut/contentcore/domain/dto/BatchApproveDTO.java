package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BatchApproveDTO extends BaseDTO {

    private List<Long> contentApproveIds;

    private Integer approveOperate;

}
