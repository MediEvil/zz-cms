package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;

import java.util.List;
import java.util.Set;


public interface IContentApproveHistoryService extends IService<CmsContentApproveHistory> {

    Set<Long> getCanApproveUserIds(Long approveId, Integer nodeLevel, Long catalogId);

    List<Long> getNodeUserByRoleId(CmsApproveNodeDetail cmsApproveNodeDetail);

}
