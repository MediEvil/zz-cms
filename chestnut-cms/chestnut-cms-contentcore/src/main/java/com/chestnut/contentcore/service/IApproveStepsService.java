package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsApproveSteps;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.domain.dto.ApproveStepsDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;

import java.util.List;


public interface IApproveStepsService extends IService<CmsApproveSteps> {

    boolean updateStepsByList(ApproveDTO dto);

    List<ApproveStepsDTO> getApproveStepInfo(Long approveId);

    Page<WaitForApproveDTO> getWaitForApproveList(Page<WaitForApproveDTO> page, String contentName, Long userId);

}
