package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsSiteApprove;
import com.chestnut.contentcore.mapper.CmsSiteApproveMapper;
import com.chestnut.contentcore.service.ISiteApproveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SiteApproveServiceImpl extends ServiceImpl<CmsSiteApproveMapper, CmsSiteApprove> implements ISiteApproveService {
    @Override
    public boolean checkCannotEdit(Long siteId) {
        long l = this.baseMapper.checkInProcess(siteId);
        if (l > 0){
            return false;
        }
        return true;
    }

    @Override
    public Long getSiteApproveId(Long siteId) {
        return this.baseMapper.getSiteApproveId(siteId);
    }

}
