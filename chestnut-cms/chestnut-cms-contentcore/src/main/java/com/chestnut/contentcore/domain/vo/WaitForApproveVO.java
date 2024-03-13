package com.chestnut.contentcore.domain.vo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WaitForApproveVO {

    private Long contentId;

    private String title;

    private String contentType;

    private String catalogName;

    private Long catalogId;

    private String siteName;

    private Long siteId;

    private LocalDateTime applyTime;

    private String applyBy;

    private Integer processStatus;

    private String nodeName;

    private Long contentApproveId;

    private String remark;


}
