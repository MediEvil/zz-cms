package com.chestnut.contentcore.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SynchronousAddDTO {
    /** 主键ID */
    private Long id;

    /** 源站点ID */
    private Long sourceSiteId;

    /** 源站点名字 */
    private String sourceSiteName;

    /** 源栏目ID */
    private Long sourceCatalogId;

    /** 源栏目名字 */
    private String sourceCatalogName;

    /** 目标站点ID */
    private Long targetSiteId;

    /** 源站点名字 */
    private String targetSiteName;

    /** 目标栏目ID */
    private Long targetCatalogId;

    /** 源栏目名字 */
    private String targetCatalogName;

    /** 同步状态(1=实体,2=引用,3=链接) */
    private String synchronousType;

    /** 同步方式(0=呈送,1=获取) */
    private String synchronousMode;

    /** 启用和禁用 */
    private String enabledFlag;
    /**
     * 目标栏目IDs
     */
    @NotEmpty
    public List<Long> catalogIds;
}
