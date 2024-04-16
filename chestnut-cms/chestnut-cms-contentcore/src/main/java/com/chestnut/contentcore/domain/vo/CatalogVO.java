package com.chestnut.contentcore.domain.vo;

import java.util.List;
import java.util.Map;

import com.chestnut.contentcore.domain.dto.SynchronousAddDTO;
import org.springframework.beans.BeanUtils;

import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.dto.PublishPipeProp;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CatalogVO {

	/*
	 * 栏目ID
	 */
    private Long catalogId;

    /*
     * 站点ID
     */
	@Min(1)
    private Long siteId;

    /*
     * 父级栏目ID
     */
	@Min(0)
    private Long parentId;

    /*
     * 父级栏目名称
     */
    private String parentName;

    /*
     * 栏目名称 
     */
    @NotBlank
    private String name;

    /*
     * 栏目logo 
     */
    private String logo;

    /*
     * logo预览地址
     */
    private String logoSrc;

    /*
     * 栏目别名
     */
    @NotBlank
    private String alias;

    /*
     * 栏目描述
     */
    private String description;

    /*
     * 所属部门编码
     */
    private String deptCode;

    /*
     * 栏目类型
     */
    @NotBlank
    private String catalogType;
    
    /*
     * 栏目目录
     */
    @NotBlank
    private String path;
    
    /*
     * 标题栏目跳转地址
     */
    private String redirectUrl;

    /*
     * 是否可见
     */
    private String visibleFlag;

    /*
     * 是否静态化
     */
    private String staticFlag;

    /*
     * 自定义首页文件名
     */
    private String indexFileName;

    /*
     * 列表页文件名规则
     */
    private String listNameRule;

    /*
     * 详情页文件名规则
     */
    private String detailNameRule;

    /*
     * 栏目层级
     */
    private Integer treeLevel;

    /*
     * 子栏目数量
     */
    private Integer childCount;

    /*
     * 当前栏目数量
     */
    private Integer contentCount;

    /*
     * 栏目状态
     */
    private Integer status;

    /*
     * 点击量
     */
    private Integer hitCount;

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
     * 栏目链接
     */
    private String link;

    private Long approveId;

    private String approveFlag;

    private ApproveDetailVO approveDetail;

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
    
    /*
     * 栏目扩展配置
     */
    private Map<String, String> configProps;

    /*
     * 栏目发布通道数据
     */
    private List<PublishPipeProp> publishPipeDatas;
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
    public static CatalogVO newInstance(CmsCatalog catalog) {
    	CatalogVO dto = new CatalogVO();
    	BeanUtils.copyProperties(catalog, dto);
    	return dto;
    }
}
