package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.dto.ApproveDTO;


public interface IApproveService extends IService<CmsApprove> {

    int addApprove(ApproveDTO dto);

    int freeze(ApproveDTO dto);

    boolean removeApprove(Long approveId);

    int editApprove(ApproveDTO dto);

    CmsApprove getSiteApproveInfo(Long siteId);

    CmsApprove getCatalogApproveInfo(Long catalogId);

}
