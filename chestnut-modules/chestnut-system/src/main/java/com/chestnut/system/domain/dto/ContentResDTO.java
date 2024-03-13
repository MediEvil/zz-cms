package com.chestnut.system.domain.dto;

import com.chestnut.system.fixed.dict.YesOrNo;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
public class ContentResDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 内容ID
     */
    @JsonProperty("description")
    private Long contentId;

    /**
     * 所属站点ID
     */
    @JsonProperty("description")
    private Long siteId;

    /**
     * 所属栏目ID
     */
    @JsonProperty("description")
    private Long catalogId;

    /**
     * 所属栏目祖级IDs
     */
    @JsonProperty("description")
    private String catalogAncestors;

    /**
     * 所属顶级栏目
     */
    @JsonProperty("description")
    private Long topCatalog;

    /**
     * 部门ID
     */
    @JsonProperty("description")
    private Long deptId;

    /**
     * 部门编码
     */
    @JsonProperty("description")
    private String deptCode;

    /**
     * 内容类型
     */
    @JsonProperty("description")
    private String contentType;

    /**
     * 标题
     */
    @JsonProperty("description")
    private String title;

    /**
     * 副标题
     */
    @JsonProperty("description")
    private String subTitle;

    /**
     * 短标题
     */
    @JsonProperty("description")
    private String shortTitle;
    /**
     * 正文内容
     */
    @JsonProperty("description")
    private String content;

    /**
     * 标题样式
     */
    @JsonProperty("description")
    private String titleStyle;

    /**
     * logo
     */
    @JsonProperty("description")
    private String logo;

    /**
     * 来源
     */
    @JsonProperty("description")
    private String source;

    /**
     * 来源URL
     */
    @JsonProperty("description")
    private String sourceUrl;

    /**
     * 是否原创
     */
    @JsonProperty("description")
    private String original;

    /**
     * 作者
     */
    @JsonProperty("description")
    private String author;

    /**
     * 录入人
     */
    @JsonProperty("description")
    private String editor;

    /**
     * 投稿会员Id
     */
    @JsonProperty("description")
    private Long contributorId;

    /**
     * 摘要
     */
    @JsonProperty("description")
    private String summary;

    /**
     * 自定义静态化文件路径
     */
    @JsonProperty("description")
    private String staticPath;

    /**
     * 内容状态
     */
    @JsonProperty("description")
    private String status;

    /**
     * 内容属性
     */
    @JsonProperty("description")
    private Integer attributes;

    /**
     * 是否链接内容
     */
    private String linkFlag;

    /**
     * 链接
     */
    private String redirectUrl;

    /**
     * 置顶标识
     */
    @JsonProperty("description")
    private Long topFlag;

    /**
     * 置顶结束时间
     */
    private LocalDateTime topDate;

    /**
     * 排序字段
     */
    @JsonProperty("description")
    private Long sortFlag;

    /**
     * 引题
     */
    @JsonProperty("description")
    private String quoteTitle;

    /**
     * 链接标题
     */
    @JsonProperty("description")
    private String linkTitle;

    /**
     * 显示时间
     */
    @JsonProperty("description")
    private LocalDateTime displayTime;

    /**
     * 是否是政府信息公开类型信息，Y-是、N-否
     */
    @JsonProperty("description")
    private String informationDisclosureFlag;

    /**
     * 显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义
     */
    @JsonProperty("description")
    private Integer displayTimeType;

    /**
     * 公开索引号
     */
    @JsonProperty("description")
    private String publicIndex;

    /**
     * 标题样式
     */
    private String titleHtml;

    /**
     * 视频
     */
    @JsonProperty("description")
    private String audio;

    /**
     * 附件
     */
    @JsonProperty("description")
    private String file;

    /**
     * 备注
     */
    @JsonProperty("description")
    private String remark;

    /**
     * 审核状态
     */
    @JsonProperty("description")
    private Integer approveStatus;

    /**
     * 审核人
     */
    @JsonProperty("description")
    private String approveBy;

    /**
     * 审核时间
     */
    @JsonProperty("description")
    private LocalDateTime approveTime;

    /**
     * 保存操作类型
     */
    @JsonProperty("description")
    private Integer saveOpe;

    /**
     * 关键词
     */
    @JsonProperty("description")
    private String[] keywords;

    /**
     * TAGs
     */
    @JsonProperty("description")
    private String[] tags;

    /**
     * 复制类型
     */
    @JsonProperty("description")
    private Integer copyType;

    /**
     * 复制源ID
     */
    @JsonProperty("description")
    private Long copyId;

    /**
     * 发布时间
     */
    @JsonProperty("description")
    private LocalDateTime publishDate;

    /**
     * 下线时间
     */
    private LocalDateTime offlineDate;

    /**
     * 上线时间
     */
    private LocalDateTime onlineDate;

    /**
     * 点赞数
     */
    @JsonProperty("description")
    private Long likeCount;

    /**
     * 评论数
     */
    private Long commentCount;

    /**
     * 收藏数
     */
    private Long favoriteCount;

    /**
     * 文章浏览数
     */
    private Long viewCount;

    /**
     * 是否锁定
     */
    private String isLock;
    /**
     * 是否开启定时任务
     */
    private String timedTasks;
    /**
     * 锁定用户名
     */
    private String lockUser;

    /**
     * 发布通道
     */
    private String[] publishPipe;


    /**
     * 发布通道属性
     */
    private Map<String, Map<String, Object>> publishPipeProps;

    /**
     * 扩展属性
     */
    private Map<String, Object> configProps;

    public boolean isLock() {
        return YesOrNo.isYes(this.isLock);
    }

    public boolean isLinkContent() {
        return YesOrNo.isYes(this.linkFlag);
    }
}
