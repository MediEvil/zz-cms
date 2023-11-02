package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.dto.ContentApproveHistoryDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface CmsContentApproveHistoryMapper extends BaseMapper<CmsContentApproveHistory> {


    @Select("""
            select  su.nick_name as userName,
                ccah.approve_level as approveLevel,
                ccah.approve_operate as ope,
                ccah.remark as remark,
                ccah.create_time as createTime
            from cms_content_approve_history ccah\s
            left join sys_user su on su.user_id = ccah.user_id
            where ccah.content_approve_id = #{contentApproveId}\s
            """)
    List<ContentApproveHistoryDTO> getApproveStepsList(@Param("contentApproveId") Long contentApproveId);

}
