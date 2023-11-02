package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsSiteApprove;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;


public interface CmsSiteApproveMapper extends BaseMapper<CmsSiteApprove> {

    @Select("""
            select count(cca.id) as num
            from cms_site_approve csa
            left join cms_content cc on cc.site_id  = csa.site_id
            left join cms_content_approve cca on cca.approve_id  = csa.approve_id
            where csa.site_id = #{siteId}
            and cca.status = 0
            """)
    long checkInProcess(@Param("siteId") Long siteId);

    @Select("""
            select csa.approve_id as approveId\s
            from cms_site_approve csa
            left join cms_approve ca on ca.id = csa.approve_id\s
            where csa.site_id = #{siteId}
            """)
    Long getSiteApproveId(@Param("siteId") Long siteId);

}
