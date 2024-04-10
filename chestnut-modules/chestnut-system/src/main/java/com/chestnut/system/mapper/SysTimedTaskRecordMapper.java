package com.chestnut.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.system.domain.SysTimedTaskRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SysTimedTaskRecordMapper extends BaseMapper<SysTimedTaskRecord> {
    /**
     * 设置逻辑删除标识为0并更新创建时间
     *
     * @param id
     * @return
     */
    @Update("UPDATE sys_timed_task_record SET deleted = 0 , create_time = now() WHERE id = #{id}")
    Long recoverById(@Param("id") Long id);

    @Select("""
            <script>
            SELECT * FROM sys_timed_task_record 
            WHERE content_id = #{contentId} 
            AND status = '1'
            AND site_id = #{siteId}
            </script>
            """)
    List<SysTimedTaskRecord> selectFailedTask(@Param("contentId") Long contentId, @Param("siteId") Long siteId);

    /**
     * 删除指定内容，忽略逻辑删除标识
     *
     * @param ids
     * @return
     */
    @Delete("""
            <script>
            DELETE FROM sys_timed_task_record WHERE id in (
            <foreach item="id" collection="ids" separator=",">
            #{id}
            </foreach>
            )
            </script>
            """)
    Long deleteByIds(@Param("ids") List<Long> ids);
}
