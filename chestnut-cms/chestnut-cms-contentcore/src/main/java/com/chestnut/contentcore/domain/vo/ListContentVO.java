package com.chestnut.contentcore.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ListContentVO {
    /*
     * 栏目名称
     */
    private String catalogName;
	/**
	 * 呈送痕迹
	 */
	private boolean submissionTrace;
	/*
	 * 内容ID
	 */
	private Long contentId;

	/*
	 * 内容ID
	 */
	private Long catalogId;

	/*
	 * 内容类型
	 */
	private String contentType;

	/*
	 * 标题
	 */
	private String title;

	/*
	 * 标题样式
	 */
    private String titleStyle;

	/*
	 * 引导图
	 */
    private String logo;

	/*
	 * 引导图预览路径
	 */
    private String logoSrc;

	/*
	 * 内部链接
	 */
    private String internalUrl;

	/*
	 * 是否原创
	 */
    private String original;

	/*
	 * 作者
	 */
    private String author;

	/*
	 * 编辑
	 */
    private String editor;

	/*
	 * 内容状态
	 */
    private String status;

	/*
	 * 内容属性值数组
	 */
    private String[] attributes;

	/*
	 * 置顶标识
	 */
    private Long topFlag;

	/*
	 * 置顶时间
	 */
    private LocalDateTime topDate;

	/*
	 * 是否锁定
	 */
    private String isLock;

	/*
	 * 是否锁定
	 */
    private String lockUser;

	/*
	 * 复制类型
	 */
    private Integer copyType;

	/*
	 * 复制源ID
	 */
    private Long copyId;

	/*
	 * 发布时间
	 */
    private LocalDateTime publishDate;

	/*
	 * 下线时间
	 */
    private LocalDateTime offlineDate;

	/*
	 * 创建人
	 */
    private String createUser;

	/*
	 * 创建时间
	 */
	private LocalDateTime createTime;

	/**
	 * 审批Id
	 */
	private Long approveId;

	/**
	 * 公开索引号
	 */
	private String publicIndex;

	/**
	 * 备注
	 */
	private String remark;

	/**
	 * 审核状态
	 */
	private Integer approveStatus;

	/**
	 * 审核人
	 */
	private String approveBy;

	/**
	 * 显示时间
	 */
	private LocalDateTime displayTime;

	/**
	 * 来源
	 */
	private String source;

	/**
	 * 审核时间
	 */
	private LocalDateTime approveTime;

	/**
	 * 附件
	 */
	private String file;

	/**
	 * 附件下载路径
	 */
	private String fileSrc;

    /**
     * 驳回原因
     */
    private String approveRejectRemark;

	/**
	 * 录入人ID
	 */
	private Long editorId;


}
