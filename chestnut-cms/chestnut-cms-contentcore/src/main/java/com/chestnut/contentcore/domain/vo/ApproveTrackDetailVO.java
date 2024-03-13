package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ApproveTrackDetailVO {

    private String nodeName;

    private LocalDateTime acceptanceTime;

    private LocalDateTime processingTime;

    private Integer approveLevel;

    private Integer approveOperate;

    private String processingBy;

    private String remark;

    private String toProcessBy;

}
