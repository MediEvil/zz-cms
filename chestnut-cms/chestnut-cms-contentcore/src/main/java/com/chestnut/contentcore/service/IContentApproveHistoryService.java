package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.dto.ContentApproveHistoryDTO;

import java.util.List;


public interface IContentApproveHistoryService extends IService<CmsContentApproveHistory> {

    List<ContentApproveHistoryDTO> getContentStepsList(Long contentApproveId);

}
