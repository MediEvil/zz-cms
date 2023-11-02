package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsCatalogApprove;


public interface ICatalogApproveService extends IService<CmsCatalogApprove> {

    /**
     * 验证当前栏目是否可更改流程
     * @param catalogId
     * @return
     * true 可修改
     * false 不可修改
     */
    boolean checkCannotEdit(Long catalogId);

    Long getCatalogApproveId(Long catalogId,Long parentCatalogId);

}
