package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.chestnut.contentcore.domain.CmsApproveSteps;
import com.chestnut.contentcore.domain.dto.ApproveStepsDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CmsApproveStepsMapper extends BaseMapper<CmsApproveSteps> {


    @Select("""
            <script>
                select a.title as contentName,a.approveId as contentApproveId ,a.contentApproveLevel as approveLevel,a.contentApproveStep as approveStep,
                a.contentId as contentId,a.catalogId as catalogId,a.contentType as contentType
                from(select cc.title as title,
                	cca.id as approveId,
                	ca.approve_level as contentApproveLevel,
                	cca.approve_step as contentApproveStep,
                	cc.content_id as contentId,
                	cc.catalog_id as catalogId,
                	cc.content_type as contentType,
                	cca.create_time as createTime
                from cms_approve_steps cas
                left join cms_content_approve cca on cca.approve_id = cas.approve_id
                left join cms_content cc on cc.content_id = cca.content_id
                left join cms_approve ca on ca.id = cca.approve_id
                where cas.object_type = 0
                and cas.object_id = #{userId}
                and cas.object_level  = cca.approve_step + 1
                and cca.status = 0
                union
                select cc.title as title,
                	cca.id as approveId,
                	ca.approve_level as contentApproveLevel,
                	cca.approve_step as contentApproveStep,
                	cc.content_id as contentId,
                	cc.catalog_id as catalogId,
                	cc.content_type as contentType,
                	cca.create_time as createTime
                from cms_approve_steps cas
                left join cms_content_approve cca on cca.approve_id = cas.approve_id
                left join cms_content cc on cc.content_id = cca.content_id
                left join cms_approve ca on ca.id = cca.approve_id
                where cas.object_type = 1
                and cas.object_id = #{roleId}
                and cas.object_level  = cca.approve_step + 1
                and cca.status = 0) a
                <if test = 'contentName != null'>
                    where a.title like #{contentName}
                </if>
                order by a.createTime desc
            </script>
            """)
    Page<WaitForApproveDTO> getWaitForList(Page<WaitForApproveDTO> page, @Param("contentName") String contentName, @Param("userId") Long userId, @Param("roleId") Long roleId);


    @Select("""
            <script>
            select cc.title as contentName,
            	cca.id as contentApproveId,
            	ca.approve_level as approveLevel,
            	cca.approve_step as approveStep,
            	cc.content_id as contentId,
            	cc.catalog_id as catalogId,
            	cc.content_type as contentType
            from cms_content_approve cca
            left join cms_content cc on cc.content_id = cca.content_id
            left join cms_approve ca on ca.id = cca.approve_id
            where cca.status = 0
            <if test = 'contentName != null'>
            and cc.title like #{contentName}
             </if>
            order by cca.create_time desc
            </script>
            """)
    Page<WaitForApproveDTO> adminGetAllList(Page<WaitForApproveDTO> page,@Param("contentName") String contentName);

    @Select("""
            <script>
            select a.id as id,a.objectType as objectType,a. objectLevel as objectLevel,a.objectId as objectId,a.ObjectName as ObjectName
            from\s
            (select cas.id as id ,cas.approve_id as approveId,cas.object_type as objectType ,cas.object_level as objectLevel,cas.object_id as objectId,sr.role_name as objectName
            from cms_approve_steps cas\s
            left join sys_role sr on sr.role_id = cas.object_id\s
            where cas.object_type = 1
            union\s
            select cas.id as id ,cas.approve_id as approveId,cas.object_type as objectType ,cas.object_level as objectLevel,cas.object_id as objectId,su.nick_name as ObjectName
            from cms_approve_steps cas\s
            left join sys_user su on su.user_id = cas.object_id\s
            where cas.object_type = 0) a
            where a.approveId = #{approveId}
            </script>
            """)
    List<ApproveStepsDTO> getApproveStepList(@Param("approveId") Long approveId);
}
