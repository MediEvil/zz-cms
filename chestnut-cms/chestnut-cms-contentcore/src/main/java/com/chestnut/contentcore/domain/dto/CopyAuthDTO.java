package com.chestnut.contentcore.domain.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CopyAuthDTO {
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
    /** 需要操作的目标站点 */
    private Long[] ids;
}
