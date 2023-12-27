package com.chestnut.contentcore.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsSynchronous;
import com.chestnut.contentcore.domain.dto.CatalogUpdateDTO;
import com.chestnut.contentcore.domain.dto.SynchronousAddDTO;

/**
 * 栏目同步关系Service接口
 * 
 * @author chestnut
 * @date 2023-11-17
 */
public interface ICmsSynchronousService extends IService<CmsSynchronous>
{
    /**
     * 查询根据栏目id栏目同步关系
     *
     *
     * @return 栏目同步关系
     */
    public List<Long> selectCmsSynchronousByCatalogId( Long sourceCatalogId, String synchronousType, String synchronousMode);
    /**
     * 添加栏目同步关系
     *
     *
     * @return 栏目同步关系
     */
    public String addSynchronizationAttribute(CatalogUpdateDTO dto);


}
