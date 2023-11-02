package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ContentApproveDTO extends BaseDTO {

    private Long id;

    private String contentName;

    private Integer approveLevel;

    private Integer status;

    private String approveName;

    private LocalDateTime createTime;

    private List<ContentApproveHistoryDTO> historyList;

}
