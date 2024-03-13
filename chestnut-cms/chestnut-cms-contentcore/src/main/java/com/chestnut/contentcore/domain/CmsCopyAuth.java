package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.chestnut.common.db.domain.BaseEntity;

/**
 * 记录共享和接受站点对象 cms_copy_auth
 * 
 * @author chestnut
 * @date 2023-11-17
 */
public class CmsCopyAuth extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 源站点ID */
//    @Excel(name = "源站点ID")
    private Long sourceSiteId;

    /** 源站点名字 */
//    @Excel(name = "源站点名字")
    private String sourceSiteName;

    /** 源栏目ID */
//    @Excel(name = "源栏目ID")
    private Long sourceCatalogId;

    /** 源栏目名字 */
//    @Excel(name = "源栏目名字")
    private String sourceCatalogName;

    /** 目标站点ID */
//    @Excel(name = "目标站点ID")
    private Long targetSiteId;

    /** 目标站点名字 */
//    @Excel(name = "目标站点名字")
    private String targetSiteName;

    /** 共享和接受状态 */
//    @Excel(name = "共享和接受状态")
    private String shareAndAcceptType;

    /** 启用和禁用 */
//    @Excel(name = "启用和禁用")
    private String enabledFlag;

    @TableField(exist = false)
    private String remark;


    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }
    public void setSourceSiteId(Long sourceSiteId) 
    {
        this.sourceSiteId = sourceSiteId;
    }

    public Long getSourceSiteId() 
    {
        return sourceSiteId;
    }
    public void setSourceSiteName(String sourceSiteName) 
    {
        this.sourceSiteName = sourceSiteName;
    }

    public String getSourceSiteName() 
    {
        return sourceSiteName;
    }
    public void setSourceCatalogId(Long sourceCatalogId) 
    {
        this.sourceCatalogId = sourceCatalogId;
    }

    public Long getSourceCatalogId() 
    {
        return sourceCatalogId;
    }
    public void setSourceCatalogName(String sourceCatalogName) 
    {
        this.sourceCatalogName = sourceCatalogName;
    }

    public String getSourceCatalogName() 
    {
        return sourceCatalogName;
    }
    public void setTargetSiteId(Long targetSiteId) 
    {
        this.targetSiteId = targetSiteId;
    }

    public Long getTargetSiteId() 
    {
        return targetSiteId;
    }
    public void setTargetSiteName(String targetSiteName) 
    {
        this.targetSiteName = targetSiteName;
    }

    public String getTargetSiteName() 
    {
        return targetSiteName;
    }
    public void setShareAndAcceptType(String shareAndAcceptType) 
    {
        this.shareAndAcceptType = shareAndAcceptType;
    }

    public String getShareAndAcceptType() 
    {
        return shareAndAcceptType;
    }
    public void setEnabledFlag(String enabledFlag) 
    {
        this.enabledFlag = enabledFlag;
    }

    public String getEnabledFlag() 
    {
        return enabledFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("sourceSiteId", getSourceSiteId())
            .append("sourceSiteName", getSourceSiteName())
            .append("sourceCatalogId", getSourceCatalogId())
            .append("sourceCatalogName", getSourceCatalogName())
            .append("targetSiteId", getTargetSiteId())
            .append("targetSiteName", getTargetSiteName())
            .append("shareAndAcceptType", getShareAndAcceptType())
            .append("enabledFlag", getEnabledFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
