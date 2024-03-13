package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MyContentVO {

    private String title;

    private String catalogName;

    private Long catalogId;

    private LocalDateTime displayTime;

    private String editor;

    private Integer approveStatus;

    private String approveBy;

    private LocalDateTime approveTime;

    private String contentStatus;

    private Long contentId;

    private String contentType;

    private Integer copyType;

    private String remark;

    private String siteName;

}
