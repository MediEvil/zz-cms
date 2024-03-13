package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ApplicationVO {

    private String title;

    private String siteName;

    private Long siteId;

    private String catalogName;

    private Long catalogId;

    private Long approveId;

    private String approveName;

    private String applyBy;

    private LocalDateTime applyTime;

    private Integer processStatus;

    private Integer processResult;

    private String nodeName;

    private Integer nodeLevel;

    private Long contentApproveId;

    private Long contentId;


}
