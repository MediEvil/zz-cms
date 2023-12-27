package com.chestnut.contentcore.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsCopyAuth;

/**
 * 记录共享和接受站点Service接口
 * 
 * @author chestnut
 * @date 2023-11-17
 */
public interface ICmsCopyAuthService extends IService<CmsCopyAuth>
{
    /**
     * 查询记录共享和接受站点
     * 
     * @param id 记录共享和接受站点主键
     * @return 记录共享和接受站点
     */
    public CmsCopyAuth selectCmsCopyAuthById(Long id);



    /**
     * 重置记录共享和接受站点
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 结果
     */
    public int resettingCmsCopyAuth(CmsCopyAuth cmsCopyAuth, Long[] ids);


}
