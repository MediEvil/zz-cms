package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsApproveSteps;
import com.chestnut.contentcore.domain.CmsCatalogApprove;
import com.chestnut.contentcore.domain.CmsSiteApprove;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.mapper.CmsApproveMapper;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.IApproveStepsService;
import com.chestnut.contentcore.service.ICatalogApproveService;
import com.chestnut.contentcore.service.ISiteApproveService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ApproveServiceImpl extends ServiceImpl<CmsApproveMapper, CmsApprove> implements IApproveService {

    @Resource
    private ICatalogApproveService catalogApproveService;
    @Resource
    private ISiteApproveService siteApproveService;
    @Resource
    private IApproveStepsService approveStepsService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addApprove(ApproveDTO dto) {
        //新增流程
        CmsApprove cmsApprove = new CmsApprove();
        BeanUtils.copyProperties(dto,cmsApprove);
        cmsApprove.setCreateTime(LocalDateTime.now());
        int addApprove = this.baseMapper.insert(cmsApprove);
        if (addApprove > 0){
            //新增流程步骤
            List<CmsApproveSteps> cmsApproveStepsList = dto.getApproveStepsDTOList().stream().map(approveStepsDTO -> {
                CmsApproveSteps cmsApproveSteps = new CmsApproveSteps();
                BeanUtils.copyProperties(approveStepsDTO, cmsApproveSteps);
                cmsApproveSteps.setCreateBy(dto.getCreateBy());
                cmsApproveSteps.setCreateTime(LocalDateTime.now());
                cmsApproveSteps.setApproveId(cmsApprove.getId());
                return cmsApproveSteps;}).toList();
            if (!approveStepsService.saveBatch(cmsApproveStepsList)){
                return 0;
            }
        }else {
            return 0;
        }
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int freeze(ApproveDTO dto) {
        CmsApprove byId = getById(dto.getId());
        byId.setStatus(dto.getStatus());
        byId.setUpdateBy(dto.getCreateBy());
        byId.setUpdateTime(LocalDateTime.now());
        int result = this.baseMapper.updateById(byId);
        if (result > 0){
            return 1;
        }
        return 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeApprove(Long approveId) {
        //删除流程具体步骤
        LambdaQueryWrapper<CmsApproveSteps> csq = new LambdaQueryWrapper<>();
        csq.eq(CmsApproveSteps::getApproveId,approveId);
        List<CmsApproveSteps> stepsList = approveStepsService.list(csq);
        List<Long> stepIdList = stepsList.stream().map(CmsApproveSteps::getId).toList();
        approveStepsService.removeBatchByIds(stepIdList);
        //查询并删除相关站点或栏目数据
        LambdaQueryWrapper<CmsCatalogApprove> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsCatalogApprove::getApproveId,approveId);
        List<CmsCatalogApprove> catalogList = catalogApproveService.list(cq);
        if (!catalogList.isEmpty()){
            List<Long> catalogIdList = catalogList.stream().map(CmsCatalogApprove::getId).collect(Collectors.toList());
            catalogApproveService.removeBatchByIds(catalogIdList);
        }
        LambdaQueryWrapper<CmsSiteApprove> sq = new LambdaQueryWrapper<>();
        sq.eq(CmsSiteApprove::getApproveId,approveId);
        List<CmsSiteApprove> siteList = siteApproveService.list(sq);
        if (!siteList.isEmpty()){
            List<Long> siteIdList = siteList.stream().map(CmsSiteApprove::getId).collect(Collectors.toList());
            siteApproveService.removeBatchByIds(siteIdList);
        }

        return removeById(approveId);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int editApprove(ApproveDTO dto) {
        String operator = dto.getCreateBy();
        //更新流程表
        CmsApprove cmsApprove = new CmsApprove();
        BeanUtils.copyProperties(dto,cmsApprove);
        cmsApprove.setUpdateTime(LocalDateTime.now());
        cmsApprove.setUpdateBy(dto.getCreateBy());
        if (!updateById(cmsApprove)){
            return 0;
        }
        //更新流程步骤表
        LambdaQueryWrapper<CmsApproveSteps> sq = new LambdaQueryWrapper<>();
        sq.eq(CmsApproveSteps::getApproveId,dto.getId());
        approveStepsService.remove(sq);
        List<CmsApproveSteps> cmsApproveStepsList = dto.getApproveStepsDTOList().stream().map(approveStepsDTO -> {
            CmsApproveSteps cmsApproveSteps = new CmsApproveSteps();
            BeanUtils.copyProperties(approveStepsDTO, cmsApproveSteps);
            cmsApproveSteps.setApproveId(cmsApprove.getId());
            cmsApproveSteps.setCreateBy(operator);
            cmsApproveSteps.setCreateTime(LocalDateTime.now());
            return cmsApproveSteps;
        }).toList();
        if (approveStepsService.saveBatch(cmsApproveStepsList)){
            return 1;
        }
        return 0;
    }

    @Override
    public CmsApprove getSiteApproveInfo(Long siteId) {
        return this.baseMapper.getSiteApprove(siteId);
    }

    @Override
    public CmsApprove getCatalogApproveInfo(Long catalogId) {
        return this.baseMapper.getCatalogApprove(catalogId);
    }


}
