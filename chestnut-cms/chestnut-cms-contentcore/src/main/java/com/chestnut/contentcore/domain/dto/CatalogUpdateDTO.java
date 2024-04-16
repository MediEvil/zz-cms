package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.validator.Dict;
import com.chestnut.system.validator.LongId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class CatalogUpdateDTO extends BaseDTO {

	/*
	 * 栏目ID
	 */
	@LongId
    private Long catalogId;

    /*
     * 栏目名称 
     */
    @NotBlank
    private String name;

    /*
     * 栏目logo 
     */
    private String logo;

    /**
     * 栏目别名
     */
    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "栏目别名只能使用大小写字母、数字、下划线组合")
    private String alias;

    /**
     * 栏目目录
     */
    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9_\\/]+$", message = "栏目路径只能使用大小写字母、数字、下划线组合")
    private String path;

    /*
     * 栏目描述
     */
    private String description;

    /*
     * 是否静态化
     */
    @NotEmpty
    @Dict(YesOrNo.TYPE)
    private String staticFlag;

    /*
     * 栏目类型
     */
    @NotBlank
    private String catalogType;
    
    /*
     * 标题栏目跳转地址
     */
    private String redirectUrl;

    /*
     * SEO关键词
     */
    private String seoKeywords;

    /*
     * SEO描述
     */
    private String seoDescription;

    /*
     * SEO标题
     */
    private String seoTitle;

    /*
     * 栏目发布通道数据
     */
    private List<PublishPipeProp> publishPipeDatas;
    
    /*
     * 自定义参数
     */
    private Map<String, Object> params;

    /**
     * 流程Id
     */
    private Long approveId;

    /**
     * 流程开关
     */
    private String approveFlag;

    private List<ApproveNodeDetailDTO> approveDetail;

    /**
     * 栏目是否开启信息公开，Y-开启、N-关闭
     */
    private String informationDisclosureFlag;

    /**
     * 信息公开有效性
     */
    private String informationDisclosureValidityFlag;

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
     * 信息公开五公开开关
     */
    private String informationDisclosureFivePublicFlag;

    /**
     * 信息公开项目公开开关
     */
    private String informationDisclosureProjectFlag;

    /**
     * 信息公开规范性文件登记号开关
     */
    private String informationDisclosureStandardCodeFlag;

    /**
     * 信息公开默认组配跳转
     */
    private String disclosureGroupJumpFlag;

    /**
     * 索引号规则，0-国标、1-其他
     */
    private Integer indexCode;
    /**
     * 呈送实体
     */
    private  List<Long> submitEntity;
    /**
     * 呈送引用
     */
    private  List<Long> submitReferences;
    /**
     * 呈送链接
     */
    private  List<Long> submissionLink;
    /**
     * 获取引用
     */
    private  List<Long> getReferences;
    /**
     * 获取链接
     */
    private  List<Long> getLink;
    /**
     * 信息同步时,同步的方式,要审核的栏目才有此选项0=录入时同步1=审核时发布
     */
    private String syncType;
    /**
     * 同步过来的已审核信息是否需要进行再次审核
     * 0=不需要1申请审核2=直接通过
     */
    private String approvedItemAuditType;
    /**
     * 同步过来的未审核信息是否需要进行再次审核
     * 0=不需要1=申请审核2=直接通过
     */
    private String unapprovedItemAuditType;

}
