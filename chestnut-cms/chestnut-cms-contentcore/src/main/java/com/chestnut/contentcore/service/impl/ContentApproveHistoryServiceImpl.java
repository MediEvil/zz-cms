package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.dto.ContentApproveHistoryDTO;
import com.chestnut.contentcore.mapper.CmsContentApproveHistoryMapper;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContentApproveHistoryServiceImpl extends ServiceImpl<CmsContentApproveHistoryMapper, CmsContentApproveHistory> implements IContentApproveHistoryService {
    @Override
    public List<ContentApproveHistoryDTO> getContentStepsList(Long contentApproveId) {
        return this.baseMapper.getApproveStepsList(contentApproveId);
    }
}
