package com.chestnut.contentcore.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsSynchronous;

/**
 * 栏目同步关系Mapper接口
 * 
 * @author chestnut
 * @date 2023-11-17
 */
public interface CmsSynchronousMapper extends BaseMapper<CmsSynchronous>
{
    /**
     * 查询栏目同步关系
     * 
     * @param id 栏目同步关系主键
     * @return 栏目同步关系
     */
    public CmsSynchronous selectCmsSynchronousById(Long id);

    /**
     * 查询栏目同步关系列表
     * 
     * @param cmsSynchronous 栏目同步关系
     * @return 栏目同步关系集合
     */
    public List<CmsSynchronous> selectCmsSynchronousList(CmsSynchronous cmsSynchronous);

    /**
     * 新增栏目同步关系
     * 
     * @param cmsSynchronous 栏目同步关系
     * @return 结果
     */
    public int insertCmsSynchronous(CmsSynchronous cmsSynchronous);

    /**
     * 修改栏目同步关系
     * 
     * @param cmsSynchronous 栏目同步关系
     * @return 结果
     */
    public int updateCmsSynchronous(CmsSynchronous cmsSynchronous);

    /**
     * 删除栏目同步关系
     * 
     * @param id 栏目同步关系主键
     * @return 结果
     */
    public int deleteCmsSynchronousById(Long id);

    /**
     * 批量删除栏目同步关系
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCmsSynchronousByIds(Long[] ids);
}
