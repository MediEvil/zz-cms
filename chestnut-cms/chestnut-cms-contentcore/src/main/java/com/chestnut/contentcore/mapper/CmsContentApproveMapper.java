package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.vo.ApproveTrackDetailVO;
import com.chestnut.contentcore.domain.vo.ApproveTrackVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;


public interface CmsContentApproveMapper extends BaseMapper<CmsContentApprove> {

    @Update("""
            <script>
            update cms_content_approve cca
            set cca.approve_step = #{approveStep},
            cca.update_by = #{updateBy},
            cca.update_time = #{updateTime},
            cca.status = #{status},
            cca.remark = #{remark}
            where cca.id = #{contentApproveId}
            and cca.version = #{version}
            </script>
            """)
    int updateContentApprove(@Param("contentApproveId") Long contentApproveId,
                             @Param("approveStep") Integer approveStep,
                             @Param("status") Integer status,
                             @Param("version") Integer version,
                             @Param("updateBy") Long updateBy,
                             @Param("remark") String remark,
                             @Param("updateTime") LocalDateTime updateTime);



    @Select("""
            select can.node_name as nodeName,ccah.create_time as acceptanceTime,
                        ccah.update_time as processingTime,ccah.approve_operate as approveOperate,
                        su.user_name as processingBy,ccah.remark as remark,ccah.approve_level as approveLevel
                        from cms_content_approve_history ccah
                        left join cms_content_approve cca on cca.id = ccah.content_approve_id
                        left join cms_approve ca on ca.id = cca.approve_id
                        left join cms_approve_node can on can.approve_id = ca.id
                        left join sys_user su on su.user_id = ccah.user_id
                        where cca.id = #{contentApproveId}
                        and can.node_level = ccah.approve_level
                        order by ccah.create_time asc ,ccah.approve_level asc
            """)
    List<ApproveTrackDetailVO> getApproveTrack(@Param("contentApproveId") Long contentApproveId);


    @Select("""
            select cc.title as title,cc1.name as catalogName, cs.name as siteName,
            cca.create_by as applyBy,cca.create_time as applyTime,ca.approve_name as approveName,
            cca.process_status as processStatus,cca.process_result as processResult,ca.id as approveId
            from cms_content_approve cca
            left join cms_content cc on cc.content_id = cca.content_id
            left join cms_catalog cc1 on cc1.catalog_id = cc.catalog_id
            left join cms_site cs on cs.site_id = cc.site_id
            left join cms_approve ca on ca.id = cca.approve_id
            where cca.id = #{contentApproveId}
            """)
    ApproveTrackVO getContentApproveInfo(@Param("contentApproveId") Long contentApproveId);

}
