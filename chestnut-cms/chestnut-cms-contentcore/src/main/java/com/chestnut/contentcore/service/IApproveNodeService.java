package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.MyContentVO;
import com.chestnut.contentcore.domain.vo.WaitForApproveVO;

import java.util.Date;
import java.util.List;


public interface IApproveNodeService extends IService<CmsApproveNode> {

    void addApproveNode(List<CmsApproveNode> steps, LoginUser user);

    void deleteApproveNode(Long nodeId, LoginUser user);

    Page<WaitForApproveVO> getWaitForApproveList(Page<WaitForApproveVO> page, String contentName, Long userId, Date beginTime, Date endTime);

    Page<MyContentVO> getMyContentList(Page<MyContentVO> page, String contentName, Long userId);

    Page<ApplicationVO> getMyApplicationList(Page<ApplicationVO> page, String contentName, String userName, Date beginTime, Date endTime, Integer processStatus);

    Page<ApplicationVO> getFinishList(Page<ApplicationVO> page, String contentName, Long userId, Date beginTime, Date endTime, Integer processStatus);

    Page<ApplicationVO> getReturnList(Page<ApplicationVO> page, String contentName, Long userId, Date beginTime, Date endTime);

}
