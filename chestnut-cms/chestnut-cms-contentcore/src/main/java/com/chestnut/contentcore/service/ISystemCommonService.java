package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.CmsSystemCommon;


public interface ISystemCommonService extends IService<CmsSystemCommon> {

    /**
     * 新增信息公开站点ID数据
     * @param siteId
     * @param user
     * @return
     */
    Boolean saveDisclosureSiteValue(Long siteId, LoginUser user);


    /**
     * 判断当前站点是否有信息公开相关数据
     * @param siteId
     * @return
     */
    Boolean findDisclosureSiteExist(Long siteId);

    /**
     * 生成公开索引码
     * @param siteId
     * @return
     */
    String buildPublicIndex(Long siteId, LoginUser user);

}
