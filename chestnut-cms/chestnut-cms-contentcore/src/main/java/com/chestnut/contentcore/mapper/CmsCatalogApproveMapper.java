package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsCatalogApprove;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;


public interface CmsCatalogApproveMapper extends BaseMapper<CmsCatalogApprove> {

    @Select("""
            select count(cca.id) as num
            from cms_catalog_approve ccaa
            left join cms_content cc on cc.catalog_id  = ccaa.catalog_id\s
            left join cms_content_approve cca on cca.approve_id  = ccaa.approve_id \s
            where ccaa.catalog_id = #{catalogId}\s
            and cca.process_status in (0,2)
            """)
    Long countInProcess(@Param("catalogId") Long catalogId);

    @Select("""
            select cca.approve_id as approveId
            from cms_catalog_approve cca\s
            left join cms_approve ca on ca.id = cca.approve_id\s
            where cca.catalog_id = #{catalogId}
            """)
    Long getCatalogApproveId(@Param("catalogId") Long catalogId);

}
