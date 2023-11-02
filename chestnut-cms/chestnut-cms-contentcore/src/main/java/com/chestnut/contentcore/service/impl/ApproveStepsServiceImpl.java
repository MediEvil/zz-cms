package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsApproveSteps;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.domain.dto.ApproveStepsDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import com.chestnut.contentcore.mapper.CmsApproveStepsMapper;
import com.chestnut.contentcore.service.IApproveStepsService;
import com.chestnut.system.domain.SysUserRole;
import com.chestnut.system.mapper.SysUserRoleMapper;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ApproveStepsServiceImpl extends ServiceImpl<CmsApproveStepsMapper, CmsApproveSteps> implements IApproveStepsService {

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStepsByList(ApproveDTO dto) {
        String operator = dto.getCreateBy();
        List<CmsApproveSteps> cmsApproveStepsList = new ArrayList<>();
        dto.getApproveStepsDTOList().forEach(approveStepsDTO -> {
            if (Objects.nonNull(approveStepsDTO.getId())){
                CmsApproveSteps cmsApproveSteps = new CmsApproveSteps();
                BeanUtils.copyProperties(approveStepsDTO,cmsApproveSteps);
                cmsApproveSteps.setUpdateBy(operator);
                cmsApproveSteps.setUpdateTime(LocalDateTime.now());
                cmsApproveStepsList.add(cmsApproveSteps);
            }
        });
        return updateBatchById(cmsApproveStepsList);
    }

    @Override
    public List<ApproveStepsDTO> getApproveStepInfo(Long approveId) {
        return this.baseMapper.getApproveStepList(approveId);
    }

    @Override
    public Page<WaitForApproveDTO> getWaitForApproveList(Page<WaitForApproveDTO> page, String contentName, Long userId) {
        //查询当前用户角色信息
        LambdaQueryWrapper<SysUserRole> q = new LambdaQueryWrapper<>();
        q.eq(SysUserRole::getUserId,userId);
        SysUserRole sysUserRole = sysUserRoleMapper.selectOne(q);
        //超级管理员查看全部待审批数据
        if (sysUserRole.getRoleId() == 1){
            return this.baseMapper.adminGetAllList(page,contentName);
        }
        return this.baseMapper.getWaitForList(page,contentName,userId,sysUserRole.getRoleId());
    }
}
