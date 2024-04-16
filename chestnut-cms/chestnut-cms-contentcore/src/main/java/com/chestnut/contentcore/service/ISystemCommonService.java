package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.CmsSystemCommon;


public interface ISystemCommonService extends IService<CmsSystemCommon> {

    /**
     * 新增信息公开节点ID数据
     * @param nodeId
     * @param user
     * @return
     */
    Boolean saveDisclosureSiteValue(Long nodeId, LoginUser user);

    /**
     * 生成公开索引码
     * @param nodeId
     * @return
     */
    String buildPublicIndex(Long nodeId, LoginUser user);

}
