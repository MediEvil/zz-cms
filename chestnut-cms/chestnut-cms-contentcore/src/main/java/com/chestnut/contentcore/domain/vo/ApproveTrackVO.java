package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ApproveTrackVO {

    private String title;

    private String catalogName;

    private String siteName;

    private String applyBy;

    private LocalDateTime applyTime;

    private String approveName;

    private Long approveId;

    private Integer processStatus;

    private LocalDateTime finishTime;

    private Long processDay;

    private Long processHour;

    private Integer processResult;

    private List<ApproveTrackDetailVO> detailVOList;

}
