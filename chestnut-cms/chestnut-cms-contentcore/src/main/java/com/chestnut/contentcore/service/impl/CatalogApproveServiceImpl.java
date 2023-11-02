package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsCatalogApprove;
import com.chestnut.contentcore.mapper.CmsCatalogApproveMapper;
import com.chestnut.contentcore.service.ICatalogApproveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;



@Service
@RequiredArgsConstructor
public class CatalogApproveServiceImpl extends ServiceImpl<CmsCatalogApproveMapper, CmsCatalogApprove> implements ICatalogApproveService {
    @Override
    public boolean checkCannotEdit(Long catalogId) {
        Long l = this.baseMapper.countInProcess(catalogId);
        if (l != 0){
            return false;
        }
        return true;
    }

    @Override
    public Long getCatalogApproveId(Long catalogId,Long parentCatalogId) {

        Long catalogApproveId = this.baseMapper.getCatalogApproveId(catalogId);
        if (Objects.nonNull(catalogApproveId)){
            return catalogApproveId;
        }else {
            if (parentCatalogId.compareTo(0L) != 0){
                Long parentApproveId = this.baseMapper.getCatalogApproveId(parentCatalogId);
                if (Objects.nonNull(parentApproveId)){
                    return parentApproveId;
                }
            }
        }
        return null;
    }
}
