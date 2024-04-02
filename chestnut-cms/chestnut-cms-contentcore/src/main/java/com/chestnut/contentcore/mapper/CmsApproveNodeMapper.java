package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.MyContentVO;
import com.chestnut.contentcore.domain.vo.WaitForApproveVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface CmsApproveNodeMapper extends BaseMapper<CmsApproveNode> {


    @Select("""
            <script>
                select cc.content_id as contentId,cc.content_type as contentType,
                cc.title as title,ca1.name as catalogName,cs.name as siteName,
                cs.site_id as siteId,ca1.catalog_id as catalogId,
                cca.create_time as applyTime,cca.create_by as applyBy,cca.process_status as processStatus,
                can.node_name as nodeName,cca.id as contentApproveId
                from cms_content cc 
                left join cms_catalog ca1 on ca1.catalog_id = cc.catalog_id
                left join cms_site cs on cs.site_id = cc.site_id
                left join cms_content_approve cca on cca.content_id = cc.content_id
                left join cms_content_approve_history ccah on cca.last_history_id  = ccah.id
                left join cms_approve_node can on can.approve_id = cca.approve_id
                where cca.process_status in (0,2)
                and ccah.approve_level = can.node_level
                and ccah.can_approve_user like concat ('%',#{userId},'%')
                <if test = 'contentName != null and contentName != ""'>
                and (cc.title like concat ('%',#{contentName},'%') 
                or  ca1.name  like concat ('%',#{contentName},'%') 
                or  cs.name   like concat ('%',#{contentName},'%'))
                </if>
                <if test = 'beginTime != null '>
                and cca.create_time &gt;= #{beginTime}
                </if>
                <if test = 'endTime != null'>
                and cca.create_time &lt;= #{endTime}
                </if>
                order by cca.create_time desc
            </script>
            """)
    Page<WaitForApproveVO> getWaitForList(Page<WaitForApproveVO> page,
                                          @Param("contentName") String contentName,
                                          @Param("userId") Long userId,
                                          @Param("beginTime") Date beginTime,
                                          @Param("endTime") Date endTime);


    @Select("""
            <script>
            select cc.content_id as contentId,cc.content_type as contentType,
                cc.title as title,ca1.name as catalogName,cs.name as siteName,
                cs.site_id as siteId,ca1.catalog_id as catalogId,
                cca.create_time as applyTime,cca.create_by as applyBy,cca.process_status as processStatus,
                can.node_name as nodeName,cca.id as contentApproveId
                from cms_content cc 
                left join cms_catalog ca1 on ca1.catalog_id = cc.catalog_id
                left join cms_site cs on cs.site_id = cc.site_id
                left join cms_content_approve cca on cca.content_id = cc.content_id
                left join cms_content_approve_history ccah on cca.last_history_id  = ccah.id
                left join cms_approve_node can on can.approve_id = cca.approve_id
                where cca.process_status in (0,2)
                and ccah.approve_level = can.node_level
                <if test = 'contentName != null and contentName != ""'>
                and (cc.title like concat ('%',#{contentName},'%') 
                or  ca1.name  like concat ('%',#{contentName},'%') 
                or  cs.name   like concat ('%',#{contentName},'%'))
                </if>
                <if test = 'beginTime != null'>
                and cca.create_time &gt;= #{beginTime}
                </if>
                <if test = 'endTime != null'>
                and cca.create_time &lt;= #{endTime}
                </if>
                order by cca.create_time desc
            </script>
            """)
    Page<WaitForApproveVO> adminGetAllList(Page<WaitForApproveVO> page,
                                           @Param("contentName") String contentName,
                                           @Param("beginTime") Date beginTime,
                                           @Param("endTime") Date endTime);


    @Select("""
            <script>
            select cc.title as title,cc1.name as catalogName,
                cc.display_time as displayTime,cc.editor as editor,
                cc.approve_status as approveStatus,cc.approve_by as approveBy,
                cc.approve_time as approveTime,cc.status as contentStatus,
                cc.content_id as contentId,cc.content_type as contentType,
                cc1.catalog_id as catalogId,cc.copy_type as copyType,cc.remark as remark,
                cs.name as siteName
                from cms_content cc
                left join cms_catalog cc1 on cc1.catalog_id = cc.catalog_id
                left join cms_site cs on cs.site_id = cc.site_id
                where cc.editor = #{nickName}
                <if test = 'contentName != null'>
                    and cc.title like #{contentName}
                </if>
            </script>
            """)
    Page<MyContentVO> getMyContentList(Page<MyContentVO> page, @Param("contentName") String contentName, @Param("nickName") String nickName);


    @Select("""
            <script>
            select cc.title as title,cs.name as siteName,cc1.name as catalogName,
            cca.approve_id as approveId,ca.approve_name as approveName,
            cca.create_time as applyTime,cca.process_status as processStatus,
            cca.process_result as processResult,can.node_name as nodeName,
            cc.content_id as contentId,cc1.catalog_id as catalogId,cca.id as contentApproveId
            from cms_content_approve cca 
            left join cms_content cc on cc.content_id = cca.content_id
            left join cms_site cs on cs.site_id = cc.site_id
            left join cms_catalog cc1 on cc1.catalog_id = cc.catalog_id
            left join cms_approve ca on ca.id = cca.approve_id
            left join cms_approve_node can on can.approve_id = ca.id
            left join cms_content_approve_history ccah on ccah.id = cca.last_history_id
            where cca.create_by = #{userName}
            and ccah.approve_level = can.node_level
            <if test = 'contentName != null and contentName != ""'>
            and (cc.title like concat ('%',#{contentName},'%') 
                or  cc1.name  like concat ('%',#{contentName},'%') 
                or  cs.name   like concat ('%',#{contentName},'%'))
            </if>
            <if test = 'beginTime != null'>
            and cca.create_time &gt;= #{beginTime}
            </if>
            <if test = 'endTime != null'>
            and cca.create_time &lt;= #{endTime}
            </if>
            <if test = 'processStatus != null'>
            and cca.process_status = #{processStatus}
            </if>
            order by cca.create_time desc
            </script>
            """)
    Page<ApplicationVO> getMyApplication(Page<ApplicationVO> page,
                                         @Param("contentName") String contentName,
                                         @Param("userName") String userName,
                                         @Param("beginTime") Date beginTime,
                                         @Param("endTime") Date endTime,
                                         @Param("processStatus") Integer processStatus);


    @Select("""
            <script>
            select cca.id disconnect
            from cms_content_approve_history ccah
            left join cms_content_approve cca on cca.id = ccah.content_approve_id
            left join cms_approve ca on cca.approve_id = ca.id
            left join cms_approve_node can on can.approve_id = ca.id
            where ccah.user_id = #{userId}
            and ccah.approve_level = can.node_level
            and can.node_type = 1
            </script>
            """)
    List<Long> getContentApproveIdsByUserId(@Param("userId") Long userId);

    @Select("""
            <script>
            select cc.title as title,cs.name as siteName,cc1.name as catalogName,
            cca.create_time as applyTime,cca.create_by as applyBy,
            cca.process_status as processStatus,can.node_name as nodeName,
            cc.content_id as contentId,cca.id as contentApproveId,
            cc1.catalog_id as catalogId
            from cms_content_approve cca 
            left join cms_content cc on cc.content_id = cca.content_id
            left join cms_site cs on cs.site_id = cc.site_id
            left join cms_catalog cc1 on cc1.catalog_id = cc.catalog_id
            left join cms_approve ca on ca.id = cca.approve_id
            left join cms_approve_node can on can.approve_id = ca.id
            left join cms_content_approve_history ccah on ccah.id = cca.last_history_id
            where ccah.approve_level = can.node_level
            <if test="idList != null and idList.size() > 0">
                and cca.id in
                <foreach collection="idList" index="index" item="item"  open="(" separator="," close=")"> \s
                    #{item}
                </foreach>
            </if>
            <if test = 'contentName != null and contentName != ""'>
                and (cc.title like concat ('%',#{contentName},'%') 
                or  cc1.name  like concat ('%',#{contentName},'%') 
                or  cs.name   like concat ('%',#{contentName},'%'))
            </if>
            <if test = 'beginTime != null'>
                and cca.create_time &gt;= #{beginTime}
            </if>
            <if test = 'endTime != null'>
                and cca.create_time &lt;= #{endTime}
            </if>
            <if test = 'processStatus != null'>
                and cca.process_status = #{processStatus}
            </if>
            order by cca.create_time desc
            </script>
            """)
    Page<ApplicationVO> getFinishList(Page<ApplicationVO> page,
                                      @Param("contentName") String contentName,
                                      @Param("idList") List<Long> idList,
                                      @Param("beginTime") Date beginTime,
                                      @Param("endTime") Date endTime,
                                      @Param("processStatus") Integer processStatus);

    @Select("""
            <script>
            select cc.title as title,cs.name as siteName,cc1.name as catalogName,
                cca.create_time as applyTime,cca.create_by as applyBy,cca.process_status as processStatus,
                can.node_name as nodeName,can.node_level as nodeLevel,cc.content_id as contentId,cca.id as contentApproveId,cc1.catalog_id as catalogId,cs.site_id as siteId
            from cms_content_approve cca 
            left join cms_content cc on cc.content_id = cca.content_id
            left join cms_site cs on cs.site_id = cc.site_id
            left join cms_catalog cc1 on cc1.catalog_id = cc.catalog_id
            left join cms_approve ca on ca.id = cca.approve_id
            left join cms_approve_node can on can.approve_id = ca.id
            left join cms_content_approve_history ccah on cca.last_history_id  = ccah.id
            where ccah.approve_level = can.node_level
            and cca.process_status = 1
            and ccah.can_approve_user like concat ('%',#{userId},'%')
             <if test = 'contentName != null and contentName != ""'>
            and (cc.title like concat ('%',#{contentName},'%') 
                or  cc1.name  like concat ('%',#{contentName},'%') 
                or  cs.name   like concat ('%',#{contentName},'%'))
            </if>
            <if test = 'beginTime != null'>
            and cca.create_time &gt;= #{beginTime}
            </if>
            <if test = 'endTime != null'>
            and cca.create_time &lt;= #{endTime}
            </if> 
            order by cca.create_time desc
            </script>
            """)
    Page<ApplicationVO> getReturnList(Page<ApplicationVO> page,
                                      @Param("contentName") String contentName,
                                      @Param("userId") Long userId,
                                      @Param("beginTime") Date beginTime,
                                      @Param("endTime") Date endTime);
}
