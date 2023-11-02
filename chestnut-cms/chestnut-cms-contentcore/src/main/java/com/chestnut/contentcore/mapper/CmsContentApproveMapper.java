package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;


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
            <script>
                select cc.title as contentName,
                ca.approve_name as approveName,
                cca.status as status,
                ca.approve_level as approveLevel,
                cca.id as id
                from cms_content_approve cca\s
                left join cms_content cc on cc.content_id = cca.content_id\s
                left join cms_approve ca on ca.id = cca.approve_id\s
                where cca.create_by = #{username}
                <if test = ' contentName != null '>
                    and cc.title = #{contentName}
                </if>
                order by cca.create_time desc
            </script>
            """)
    Page<ContentApproveDTO> getContentApproveList(Page page, @Param("contentName") String contentName, @Param("username") String username);

}
