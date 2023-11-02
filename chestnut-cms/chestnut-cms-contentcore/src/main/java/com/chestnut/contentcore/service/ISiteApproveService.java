package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsSiteApprove;


public interface ISiteApproveService extends IService<CmsSiteApprove> {

    /**
     * 验证当前站点是否可更改流程
     * @param siteId
     * @return
     * true 可修改
     * false 不可修改
     */
    boolean checkCannotEdit(Long siteId);

    Long getSiteApproveId(Long siteId);

}
