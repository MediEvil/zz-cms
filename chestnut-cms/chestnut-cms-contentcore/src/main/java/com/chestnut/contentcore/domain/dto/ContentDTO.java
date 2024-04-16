package com.chestnut.contentcore.domain.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.chestnut.common.security.domain.LoginUser;
import org.springframework.beans.BeanUtils;

import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.enums.ContentOpType;
import com.chestnut.contentcore.fixed.dict.ContentAttribute;
import com.chestnut.contentcore.util.InternalUrlUtils;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class ContentDTO {
	
	/**
	 * 操作类型
	 */
	private ContentOpType opType;

	/**
	 * 内容ID
	 */
	private Long contentId;

	/**
	 * 栏目ID
	 */
	private Long catalogId;

    /**
     * 内容类型
     */
	private String contentType;

	/**
	 * 标题
	 */
	private String title;

	/**
	 * 副标题
	 */
    private String subTitle;

    /**
     * 短标题
     */
    private String shortTitle;

    /**
     * 标题样式
     */
    private String titleStyle;

    /**
     * 引导图
     */
    private String logo;

    /**
     * 引导图预览路径
     */
    private String logoSrc;
    
    /**
     * 发布链接
     */
    private String link;

    /**
     * 来源名称
     */
    private String source;

    /**
     * 来源URL
     */
    private String sourceUrl;

    /**
     * 是否原创
     */
    private String original;

    /**
     * 作者
     */
    private String author;

    /**
     * 录入人
     */
    private String editor;
	
    /**
	 * 摘要
	 */
    private String summary;

    /**
     * 是否链接内容
     */
    private String linkFlag;

    /**
     * 链接
     */
    private String redirectUrl;

    /**
     * 内容属性值数组
     */
    private String[] attributes;

    /**
     * 关键词
     */
    private String[] keywords;

    /**
     * TAG
     */
    private String[] tags;

    /**
     * 发布时间
     */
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
     * 发布通道
     */
    private String[] publishPipe;
    
    /**
     * 独立模板
     */
    private Map<String, Object> template;

	/**
	 * 独立路径
	 */
	private String staticPath;

	/**
     * 备注
     */
	private String remark;

	/**
	 * 创建时间
	 */
	private LocalDateTime createTime;
	
	/**
	 * 发布通道配置
	 */
	private List<PublishPipeProp> publishPipeProps;
	
	/**
	 * 栏目扩展配置
	 */
	private Map<String, Object> catalogConfigProps = new HashMap<>(); 
	
	/**
	 * 自定义参数
	 */
	private Map<String, Object> params;

	private String status;

	private LoginUser createBy;

	private Long approveId;

	private String informationDisclosureFlag;

	/**
	 * 标题样式
	 */
	private String titleHtml;

	/**
	 * 引题
	 */
	private String quoteTitle;

	/**
	 * 链接标题
	 */
	private String linkTitle;

	/**
	 * 视频
	 */
	private String audio;

	/**
	 * 附件
	 */
	private String file;

	/**
	 * 显示时间
	 */
	private LocalDateTime displayTime;

	/**
	 * 显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义
	 */
	private Integer displayTimeType;

	/**
	 * 保存操作类型
	 */
	private Integer saveOpe;
	/**
	 * 是否开启定时任务
	 */
	private String timedTasks;

	/**
	 * 信息公开组配分类id
	 */
	private Long disclosureGroupClassId;

	/**
	 * 信息公开组配分类名称
	 */
	private String disclosureGroupClassName;

	/**
	 * 信息公开节点id
	 */
	private Long disclosureNodeId;

	/**
	 * 信息公开节点名称
	 */
	private String disclosureNodeName;

	/**
	 * 信息公开主题分类id集
	 */
	private String disclosureThemeClassId;

	/**
	 * 信息公开主题分类名称集
	 */
	private String disclosureThemeClassName;

	/**
	 * 信息公开服务对象分类value集
	 */
	private String disclosureServerObjectValue;

	/**
	 * 信息公开服务对象名称集
	 */
	private String disclosureServerObjectName;

	/**
	 * 信息公开体裁分类value集
	 */
	private String disclosureGenreClassValue;

	/**
	 * 信息公开体裁分类名称集
	 */
	private String disclosureGenreClassName;

	/**
	 * 信息公开发布机构id
	 */
	private Long disclosurePublishAgencyId;

	/**
	 * 信息公开发布机构名称
	 */
	private String disclosurePublishAgencyName;

	/**
	 * 信息公开五公开分类value集
	 */
	private String disclosureFivePublicValue;

	/**
	 * 信息公开五公开分类名称集
	 */
	private String disclosureFivePublicName;

	/**
	 * 信息公开项目公开分类value集
	 */
	private String disclosureProjectValue;

	/**
	 * 信息公开项目公开分类名称集
	 */
	private String disclosureProjectName;

	/**
	 * 信息公开有效性value集
	 */
	private Integer disclosureValidityValue;

	/**
	 * 信息公开有效性名称
	 */
	private String disclosureValidityName;

	/**
	 * 信息公开公开方式value
	 */
	private Integer disclosureWayValue;

	/**
	 * 信息公开公开方式名称
	 */
	private String disclosureWayName;

	/**
	 * 信息公开审核程序value
	 */
	private Integer disclosureApproveSystemValue;

	/**
	 * 信息公开审核程序名称
	 */
	private String disclosureApproveSystemName;

	/**
	 * 信息公开文件编号
	 */
	private String disclosureFileCode;

	/**
	 * 信息公开规范性文件登记号
	 */
	private String disclosureStandardFileCode;

	/**
	 * 成文日期
	 */
	private LocalDateTime writtenDate;

	/**
	 * 废止日期
	 */
	private LocalDateTime abolishDate;

	/**
	 * 信息公开专用html
	 */
	private String disclosureHtml;

	/**
	 * 录入人ID
	 */
	private Long editorId;
	
	public static ContentDTO newInstance(CmsContent cmsContent) {
		ContentDTO dto = new ContentDTO();
		BeanUtils.copyProperties(cmsContent, dto);
		dto.setAttributes(ContentAttribute.convertStr(cmsContent.getAttributes()));
		if (StringUtils.isNotEmpty(dto.getLogo())) {
			dto.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(dto.getLogo()));
		}
		return dto;
	}
}
