package com.chestnut.contentcore.domain.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CmsArticleDetailDTO {
    /**
     * 内容ID
     */
    private Long contentId;

    /**
     * 站点ID
     */
    private Long siteId;

    /**
     * 正文详情（json）
     */
    private String contentJson;

    /**
     * 正文详情（html）
     */
    private String contentHtml;

    /**
     * 分页标题
     */
    private String pageTitles;

    /**
     * 是否下载远程图片
     */
    private String downloadRemoteImage;
}
