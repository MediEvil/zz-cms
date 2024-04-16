package com.chestnut.contentcore.domain.vo;

import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsInformationDisclosureBasicSetting;
import com.chestnut.contentcore.domain.CmsInformationDisclosureNode;
import com.chestnut.contentcore.domain.dto.PublishPipeProp;
import com.chestnut.contentcore.fixed.dict.ContentAttribute;
import com.chestnut.contentcore.util.InternalUrlUtils;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter 
@Setter
public class ContentVO {
    /**
     * 文章正文（html格式）
     */
    private String contentHtml;

	/**
	 * 内容ID
	 */
	private Long contentId;

	/**
	 * 栏目ID
	 */
	private Long catalogId;
    
	/**
	 * 栏目名称
	 */
    private String catalogName;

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
     * 是否显示副标题，用户偏好设置(Y/N)
     */
	private String showSubTitle;

    /**
     * 引导图
     */
    private String logo;

    /**
     * 引导图预览路径
     */
    private String logoSrc;

    /**
     * 视频
     */
    private String audio;

    /**
     * 视频预览路径
     */
    private String audioSrc;

    /**
     * 附件
     */
    private String file;

    /**
     * 附件预览路径
     */
    private String fileSrc;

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
     * 内容状态
     */
    private String status;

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
     * 置顶标识
     */
    private Long topFlag;

    /**
     * 置顶时间
     */
    private Date topDate;

    /**
     * 关键词
     */
    private String[] keywords;

    /**
     * TAG
     */
    private String[] tags;

    /**
     * 是否锁定
     */
    private String isLock;

    /**
     * 锁定人
     */
    private String lockUser;

    /**
     * 复制类型
     */
    private Integer copyType;

    /**
     * 复制源ID
     */
    private Long copyId;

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
     * 发布通道
     */
    private String[] publishPipe;

    /**
     * 独立路径
     */
    private String staticPath;

    /**
     * 是否开启定时任务
     */
    private String timedTasks;

    /**
     * 显示时间
     */
    private LocalDateTime displayTime;

    /**
     * 显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义
     */
    private Integer displayTimeType;

    /**
     * 引题
     */
    private String quoteTitle;

    /**
     * 链接标题
     */
    private String linkTitle;
    
    /**
     * 发布通道配置
     */
    private List<PublishPipeProp> publishPipeProps;
    
    /**
     * 备注
     */
	private String remark;

	/**
	 * 创建时间
	 */
	private LocalDateTime createTime;

    /**
     * 是否是政府信息公开类型信息，Y-是、N-否
     */
    private String informationDisclosureFlag;

    /**
     * 公开索引码
     */
    private String publicIndex;
	
	/**
	 * 栏目扩展配置
	 */
	private Map<String, Object> catalogConfigProps = new HashMap<>();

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

    private CmsInformationDisclosureBasicSetting basicSetting;

    private String catalogInformationDisclosureFlag;

    private String catalogInformationDisclosureValidityFlag;

    private String catalogInformationDisclosureFivePublicFlag;

    private String catalogInformationDisclosureProjectFlag;

    private String catalogInformationDisclosureStandardCodeFlag;

    private String catalogInformationDisclosureGroupId;

    private String catalogInformationDisclosureGroupName;

    private String catalogInformationDisclosureNodeId;

    private String catalogInformationDisclosureNodeName;

    /**
     * 信息公开专用html
     */
    private String disclosureHtml;

    /**
     * 录入人ID
     */
    private Long editorId;
	
	/**
	 * 自定义参数
	 */
	private Map<String, Object> params;
	
	public static ContentVO newInstance(CmsContent cmsContent) {
		ContentVO dto = new ContentVO();
		BeanUtils.copyProperties(cmsContent, dto);
		dto.setAttributes(ContentAttribute.convertStr(cmsContent.getAttributes()));
		if (StringUtils.isNotEmpty(dto.getLogo())) {
			dto.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(dto.getLogo()));
		}
		return dto;
	}
}
