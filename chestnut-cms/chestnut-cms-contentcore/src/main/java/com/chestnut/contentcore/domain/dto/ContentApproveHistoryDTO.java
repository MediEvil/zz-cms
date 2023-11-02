package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ContentApproveHistoryDTO extends BaseDTO {

    private String userName;

    private Integer approveLevel;

    private Integer ope;

    private String remark;

    private LocalDateTime createTime;

}
