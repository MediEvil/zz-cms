package com.chestnut.contentcore.domain;

import lombok.NoArgsConstructor;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.chestnut.common.db.domain.BaseEntity;

/**
 * 栏目同步关系对象 cms_synchronous
 * 
 * @author chestnut
 * @date 2023-11-17
 */
@NoArgsConstructor
public class CmsSynchronous extends BaseEntity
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

    /** 源站点名字 */
//    @Excel(name = "源站点名字")
    private String targetSiteName;

    /** 目标栏目ID */
//    @Excel(name = "目标栏目ID")
    private Long targetCatalogId;

    /** 源栏目名字 */
//    @Excel(name = "源栏目名字")
    private String targetCatalogName;

    /** 同步状态(1=实体,2=引用,3=链接) */
//    @Excel(name = "同步状态(1=实体,2=引用,3=链接)")
    private String synchronousType;

    /** 同步方式(0=呈送,1=获取) */
//    @Excel(name = "同步方式(0=呈送,1=获取)")
    private String synchronousMode;

    /** 启用和禁用 */
//    @Excel(name = "启用和禁用")
    private String enabledFlag;


    public CmsSynchronous(Long sourceSiteId, String sourceSiteName,  Long sourceCatalogId,String sourceCatalogName, String synchronousType, String synchronousMode) {
        this.sourceSiteId = sourceSiteId;
        this.sourceSiteName = sourceSiteName;
        this.sourceCatalogId = sourceCatalogId;
        this.sourceCatalogName = sourceCatalogName;
        this.synchronousType = synchronousType;
        this.synchronousMode = synchronousMode;
    }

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
    public void setTargetCatalogId(Long targetCatalogId) 
    {
        this.targetCatalogId = targetCatalogId;
    }

    public Long getTargetCatalogId() 
    {
        return targetCatalogId;
    }
    public void setTargetCatalogName(String targetCatalogName) 
    {
        this.targetCatalogName = targetCatalogName;
    }

    public String getTargetCatalogName() 
    {
        return targetCatalogName;
    }
    public void setSynchronousType(String synchronousType) 
    {
        this.synchronousType = synchronousType;
    }

    public String getSynchronousType() 
    {
        return synchronousType;
    }
    public void setSynchronousMode(String synchronousMode) 
    {
        this.synchronousMode = synchronousMode;
    }

    public String getSynchronousMode() 
    {
        return synchronousMode;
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
            .append("targetCatalogId", getTargetCatalogId())
            .append("targetCatalogName", getTargetCatalogName())
            .append("synchronousType", getSynchronousType())
            .append("synchronousMode", getSynchronousMode())
            .append("enabledFlag", getEnabledFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
