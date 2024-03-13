package com.chestnut.contentcore.domain.dto;

import com.chestnut.contentcore.domain.CmsContent;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SortDTO {
    /**
     * 是否升序
     */
    public String isAsc;
    /**
     * 源栏目ID
     */
    public Long catalogId;
    /**
     * 排序类型
     */
    public String sortType;
    /**
     * 排序内容
     */
    public List<CmsContent> contents;
}
