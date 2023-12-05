package com.chestnut.contentcore.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsSynchronous;

/**
 * 栏目同步关系Service接口
 * 
 * @author chestnut
 * @date 2023-11-17
 */
public interface ICmsSynchronousService extends IService<CmsSynchronous>
{

    /**
     * 查询栏目同步关系
     *
     *
     * @return 栏目同步关系
     */
    public String addSynchronizationAttribute(List<Long> catalogIds,Long sourceCatalogId,String synchronousType,String synchronousMode);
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
     * @param userName
     * @return 结果
     */
    public int insertCmsSynchronous(CmsSynchronous cmsSynchronous,String userName);

    /**
     * 修改栏目同步关系
     * 
     * @param cmsSynchronous 栏目同步关系
     * @return 结果
     */
    public int updateCmsSynchronous(CmsSynchronous cmsSynchronous);

    /**
     * 批量删除栏目同步关系
     * 
     * @param ids 需要删除的栏目同步关系主键集合
     * @return 结果
     */
    public int deleteCmsSynchronousByIds(Long[] ids);

    /**
     * 删除栏目同步关系信息
     * 
     * @param id 栏目同步关系主键
     * @return 结果
     */
    public int deleteCmsSynchronousById(Long id);
}
