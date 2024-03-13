package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface CmsApproveMapper extends BaseMapper<CmsApprove> {

    @Select("""
            select ca.id as id ,ca.approve_name as approveName
            from cms_approve ca\s
            left join cms_site_approve csa on csa.approve_id = ca.id\s
            where csa.site_id = #{siteId}
            """)
    CmsApprove getSiteApprove(@Param("siteId") Long siteId);



    @Select("""
            select ca.id as id ,ca.approve_name as approveName
            from cms_approve ca\s
            left join cms_catalog_approve cca on cca.approve_id = ca.id\s
            where cca.catalog_id  = #{catalogId}
            """)
    CmsApprove getCatalogApprove(@Param("catalogId") Long catalogId);

    @Select("""
            select cc.name as catalogName,cs.name as siteName
            from cms_catalog cc 
            left join cms_site cs on cs.site_id = cc.site_id
            where cc.approve_id = #{approveId}
            and cc.approve_flag = 'Y'
            """)
    List<ApplicationVO> getCatalogByApproveId(@Param("approveId") Long approveId);


}
