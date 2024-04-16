package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CatalogAddDTO extends BaseDTO {
	
	/**
	 * 所属站点ID
	 */
	private Long siteId;

    /**
     * 父级栏目ID
     */
    private Long parentId = 0L;

    /**
     * 栏目名称 
     */
    @NotBlank
    private String name;
    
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

    /**
     * 栏目类型
     */
    @NotBlank
    private String catalogType;

    @NotBlank
    private String approveFlag;

    private Long approveId;

    private List<ApproveNodeDetailDTO> approveDetail;

    private String informationDisclosureFlag;

    private Integer indexCode;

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
}
