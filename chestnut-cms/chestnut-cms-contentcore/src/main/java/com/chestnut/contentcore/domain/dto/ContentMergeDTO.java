package com.chestnut.contentcore.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ContentMergeDTO {
    /**
     * 信息ID集合
     */
    @NotEmpty
    private List<Long> contentIds;
    //栏目id
    private Long catalogId;
    //信息间隔
    private int interval;
    //按创建时间排序0=降序 1=升序
    private int sort;
    //原信息是否删除0=否 1=是
    private int delete;


}
