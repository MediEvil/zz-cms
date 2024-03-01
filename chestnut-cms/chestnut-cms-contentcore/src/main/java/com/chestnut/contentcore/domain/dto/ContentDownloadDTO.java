package com.chestnut.contentcore.domain.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter
@Setter
public class ContentDownloadDTO {
    /**
     * 信息ID集合
     */

    private  List<Long> contentIds;
    //当前栏目id
    private  Long catalogId;
    private Integer approveStatus;
    //检索标题
    private  String title;
    private   String contentType;
    private String fieldOfSearch;
    //内容状态
    private  String status;
    //导出开始条数
    private   Integer pageSizeBegin;
    //导出结束条数
    private  Integer pageSizeEnd;
    private Date beginTime;
    private Date endTime;


}
