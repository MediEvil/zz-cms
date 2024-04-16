package com.chestnut.contentcore.domain;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chestnut.common.db.domain.BaseEntityWithLogicDelete;
import com.chestnut.system.annotation.ExcelDictField;
import com.chestnut.system.config.converter.DictConverter;
import com.chestnut.system.config.converter.YesOrNoConverter;
import com.chestnut.system.fixed.dict.Gender;
import com.chestnut.system.fixed.dict.UserStatus;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.validator.Dict;
import lombok.Getter;
import lombok.Setter;
import org.simpleframework.xml.convert.Convert;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 内容表对象 [cms_content]
 * 
 * @author 兮玥
 * @email 190785909@qq.com
 */
@Getter
@Setter
@TableName(value = CmsContent.TABLE_NAME, autoResultMap = true)
public class CmsContent extends BaseEntityWithLogicDelete {

    private static final long serialVersionUID=1L;
    
    public static final String TABLE_NAME = "cms_content";
    
    public static final Map<String, SFunction<CmsContent, ?>> MAP_PARAMS = Map.of(
            "publishDate", CmsContent::getPublishDate,"createTime", CmsContent::getCreateTime,
            "viewCount", CmsContent::getViewCount, "favoriteCount", CmsContent::getFavoriteCount,
            "likeCount", CmsContent::getLikeCount, "commentCount", CmsContent::getCommentCount);
    
    public static SFunction<CmsContent, ?> getSFunction(String key) {
    	return MAP_PARAMS.get(key);
    }

    /**
     * 内容ID
     */
    @ExcelIgnore
    @TableId(value = "content_id", type = IdType.INPUT)
    private Long contentId;

    /**
     * 所属站点ID
     */
    @ExcelIgnore
    private Long siteId;

    /**
     * 所属栏目ID
     */
    @ExcelIgnore
    private Long catalogId;

    /**
     * 所属栏目祖级IDs
     */
    @ExcelIgnore
    private String catalogAncestors;

    /**
     * 所属顶级栏目
     */
    @ExcelIgnore
    private Long topCatalog;

    /**
     * 部门ID
     */
    @ExcelIgnore
    private Long deptId;

    /**
     * 部门编码
     */
    @ExcelIgnore
    private String deptCode;

    /**
     * 内容类型
     */
    @ExcelIgnore
    private String contentType;

    /**
     * 标题
     */
    @ColumnWidth(20)
    @ExcelProperty("内容标题")
    private String title;

    /**
     * 副标题
     */
    @ColumnWidth(20)
    @ExcelProperty("副标题")
    private String subTitle;

    /**
     * 短标题
     */
    @ColumnWidth(20)
    @ExcelProperty("短标题")
    private String shortTitle;
    /**
     * 正文内容
     */
    @ColumnWidth(20)
    @ExcelProperty("正文内容")
    @TableField(exist = false)
    private String content;

    /**
     * 标题样式
     */
    @ExcelIgnore
    private String titleStyle;

    /**
     * logo
     */
    @ExcelIgnore
    private String logo;

    /**
     * 来源
     */
    @ColumnWidth(20)
    @ExcelProperty("来源")
    private String source;

    /**
     * 来源URL
     */
    @ColumnWidth(20)
    @ExcelProperty("来源URL")
    private String sourceUrl;

    /**
     * 是否原创
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "是否原创",converter = YesOrNoConverter.class)
    private String original;

    /**
     * 作者
     */
    @ColumnWidth(20)
    @ExcelProperty("作者")
    private String author;

    /**
     * 录入人
     */
    @ColumnWidth(20)
    @ExcelProperty("编辑")
    private String editor;

    /**
     * 投稿会员Id
     */
    @ExcelIgnore
    private Long contributorId;

    /**
     * 摘要
     */
    @ColumnWidth(20)
    @ExcelProperty("摘要")
    private String summary;

    /**
     * 自定义静态化文件路径
     */
    @ExcelIgnore
    private String staticPath;

    /**
     * 内容状态
     */
    @ExcelIgnore
    private String status;

    /**
     * 内容属性
     */
    @ExcelIgnore
    private Integer attributes;

    /**
     * 是否链接内容
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "是否链接内容",converter = YesOrNoConverter.class)
    private String linkFlag;

    /**
     * 链接
     */
    @ColumnWidth(20)
    @ExcelProperty("链接")
    private String redirectUrl;

    /**
     * 置顶标识
     */
    @ExcelIgnore
    private Long topFlag;

    /**
     * 置顶结束时间
     */
    @ExcelIgnore
    private LocalDateTime topDate;

    /**
     * 排序字段
     */
    @ExcelIgnore
    private Long sortFlag;

    /**
     * 引题
     */
    @ColumnWidth(20)
    @ExcelProperty("引题")
    private String quoteTitle;

    /**
     * 链接标题
     */
    @ColumnWidth(20)
    @ExcelProperty("链接标题")
    private String linkTitle;

    /**
     * 显示时间
     */
    @ColumnWidth(20)
    @ExcelProperty("显示时间")
    private LocalDateTime displayTime;

    /**
     * 是否是政府信息公开类型信息，Y-是、N-否
     */
    @ColumnWidth(20)
    @ExcelProperty("是否是政府信息公开类型信息")
    private String informationDisclosureFlag;

    /**
     * 显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义
     */
    @ExcelIgnore
    private Integer displayTimeType;

    /**
     * 公开索引号
     */
    @ColumnWidth(20)
    @ExcelProperty("公开索引号")
    private String publicIndex;

    /**
     * 标题样式
     */
    @ExcelIgnore
    private String titleHtml;

    /**
     * 视频
     */
    @ExcelIgnore
    private String audio;

    /**
     * 附件
     */
    @ExcelIgnore
    private String file;

    /**
     * 备注
     */
    @ExcelIgnore
    private String remark;

    /**
     * 审核状态
     */
    @ExcelIgnore
    private Integer approveStatus;

    /**
     * 审核人
     */
    @ExcelIgnore
    private String approveBy;

    /**
     * 审核时间
     */
    @ExcelIgnore
    private LocalDateTime approveTime;

    /**
     * 保存操作类型
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer saveOpe;

    /**
     * 关键词
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private String[] keywords;

    /**
     * TAGs
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private String[] tags;

    /**
     * 复制类型
     */
    @ColumnWidth(20)
    @ExcelProperty("复制类型")
    private Integer copyType;

    /**
     * 复制源ID
     */
    @ColumnWidth(20)
    @ExcelProperty("复制源ID")
    private Long copyId;

    /**
     * 发布时间
     */
    @ColumnWidth(20)
    @ExcelProperty("发布时间")
    private LocalDateTime publishDate;

    /**
     * 下线时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 设置字段策略为：忽略判断
    @ColumnWidth(20)
    @ExcelProperty("下线时间")
    private LocalDateTime offlineDate;

    /**
     * 上线时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 设置字段策略为：忽略判断
    @ColumnWidth(20)
    @ExcelProperty("上线时间")
    private LocalDateTime onlineDate;

    /**
     * 点赞数
     */
    @ColumnWidth(20)
    @ExcelProperty("点赞数")
    private Long likeCount;

    /**
     * 评论数
     */
    @ColumnWidth(20)
    @ExcelProperty("评论数")
    private Long commentCount;

    /**
     * 收藏数
     */
    @ColumnWidth(20)
    @ExcelProperty("收藏数")
    private Long favoriteCount;

    /**
     * 文章浏览数
     */
    @ColumnWidth(20)
    @ExcelProperty("文章浏览数")
    private Long viewCount;

    /**
     * 是否锁定
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "是否锁定",converter = YesOrNoConverter.class)
    private String isLock;
    /**
     * 是否开启定时任务
     */
    @ExcelIgnore
    private String timedTasks;
    /**
     * 锁定用户名
     */
    @ColumnWidth(20)
    @ExcelProperty("锁定用户名")
    private String lockUser;

    /**
     * 发布通道
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private String[] publishPipe;


    @TableField(exist = false)
    private String catalogName;

    @TableField(exist = false)
    private Boolean isUpdateQuote;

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



    /**
     * 发布通道属性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private Map<String, Map<String, Object>> publishPipeProps;

    /**
     * 扩展属性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private Map<String, Object> configProps;
    
    public boolean isLock() {
    	return YesOrNo.isYes(this.isLock);
    }
    
    public boolean isLinkContent() {
    	return YesOrNo.isYes(this.linkFlag);
    }
}
