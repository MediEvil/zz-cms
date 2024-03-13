package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.dto.ApproveBindDTO;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.ApproveDetailVO;

import java.util.List;


public interface IApproveService extends IService<CmsApprove> {

    int addApprove(ApproveDTO dto);

    int freeze(ApproveDTO dto);

    int statusSwitch(ApproveDTO dto);

    boolean removeApprove(Long approveId);

    int editApprove(ApproveDTO dto);

    CmsApprove getSiteApproveInfo(Long siteId);

    CmsApprove getCatalogApproveInfo(Long catalogId);

    ApproveDetailVO getCatalogOrSiteApproveDetail(Long id);

    boolean bindApprove(ApproveBindDTO dto);

    List<ApplicationVO> getCatalogByApproveId(Long approveId);

}
