package com.chestnut.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.system.domain.SysTimedTaskRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ISysTimedTaskRecordService extends IService<SysTimedTaskRecord> {

    /**
     * 物理删除内容
     *
     * @param
     */
    void deleteByIds(List<Long> ids);

    /**
     * 查询失败任务
     *
     * @param contentId
     * @return
     */
    List<SysTimedTaskRecord> selectFailedTask(Long contentId, Long siteId);

    /**
     * 恢复逻辑删除并修改创建时间
     *
     * @param id
     * @return
     */
    Long recoverById(@Param("id") Long id);


}
