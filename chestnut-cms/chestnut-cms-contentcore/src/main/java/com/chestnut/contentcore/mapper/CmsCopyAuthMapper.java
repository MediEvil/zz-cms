package com.chestnut.contentcore.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsCopyAuth;

/**
 * 记录共享和接受站点Mapper接口
 * 
 * @author chestnut
 * @date 2023-11-17
 */
public interface CmsCopyAuthMapper extends BaseMapper<CmsCopyAuth>
{
    /**
     * 查询记录共享和接受站点
     * 
     * @param id 记录共享和接受站点主键
     * @return 记录共享和接受站点
     */
    public CmsCopyAuth selectCmsCopyAuthById(Long id);

    /**
     * 查询记录共享和接受站点列表
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 记录共享和接受站点集合
     */
    public List<CmsCopyAuth> selectCmsCopyAuthList(CmsCopyAuth cmsCopyAuth);

    /**
     * 新增记录共享和接受站点
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 结果
     */
    public int insertCmsCopyAuth(CmsCopyAuth cmsCopyAuth);

    /**
     * 修改记录共享和接受站点
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 结果
     */
    public int updateCmsCopyAuth(CmsCopyAuth cmsCopyAuth);

    /**
     * 删除记录共享和接受站点
     * 
     * @param id 记录共享和接受站点主键
     * @return 结果
     */
    public int deleteCmsCopyAuthById(Long id);

    /**
     * 批量删除记录共享和接受站点
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCmsCopyAuthByIds(Long[] ids);
}
