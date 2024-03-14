package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.MyContentVO;
import com.chestnut.contentcore.domain.vo.WaitForApproveVO;
import com.chestnut.contentcore.mapper.CmsApproveNodeMapper;
import com.chestnut.contentcore.service.IApproveNodeDetailService;
import com.chestnut.contentcore.service.IApproveNodeService;
import com.chestnut.system.domain.SysUserRole;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.mapper.SysUserRoleMapper;
import com.chestnut.system.service.ISysUserService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ApproveNodeServiceImpl extends ServiceImpl<CmsApproveNodeMapper, CmsApproveNode> implements IApproveNodeService {

    @Resource
    private IApproveNodeDetailService approveNodeDetailService;
    @Resource
    private SysUserRoleMapper sysUserRoleMapper;
    @Resource
    private ISysUserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addApproveNode(List<CmsApproveNode> steps, LoginUser user) {
        steps.forEach(cmsApproveNode -> {
            //ID不为空为修改，主要是修改节点的层级
            //ID为空为新增，增加节点数据
            if (Objects.nonNull(cmsApproveNode.getId())) {
                cmsApproveNode.setUpdateBy(user.getUsername());
                cmsApproveNode.setUpdateTime(LocalDateTime.now());
                this.updateById(cmsApproveNode);
            }
            else {
                cmsApproveNode.setCreateBy(user.getUsername());
                cmsApproveNode.setCreateTime(LocalDateTime.now());
                this.save(cmsApproveNode);
            }
        });
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteApproveNode(Long nodeId, LoginUser user) {
        CmsApproveNode byId = this.getById(nodeId);
        LambdaQueryWrapper<CmsApproveNodeDetail> detailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        detailLambdaQueryWrapper.eq(CmsApproveNodeDetail::getNodeId, nodeId);
        List<CmsApproveNodeDetail> list = approveNodeDetailService.list(detailLambdaQueryWrapper);
        if (!list.isEmpty()) {
            approveNodeDetailService.removeBatchByIds(list);
        }
        LambdaQueryWrapper<CmsApproveNode> nodeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        nodeLambdaQueryWrapper.eq(CmsApproveNode::getApproveId, byId.getApproveId());
        nodeLambdaQueryWrapper.gt(CmsApproveNode::getNodeLevel, byId.getNodeLevel());
        List<CmsApproveNode> nodeList = this.list(nodeLambdaQueryWrapper);
        nodeList.forEach(cmsApproveNode -> {
            cmsApproveNode.setNodeLevel(cmsApproveNode.getNodeLevel() - 1);
            cmsApproveNode.updateBy(user.getUsername());
        });
        this.updateBatchById(nodeList);
        this.removeById(nodeId);

    }

    @Override
    public Page<WaitForApproveVO> getWaitForApproveList(Page<WaitForApproveVO> page, String contentName, Long userId, Date beginTime, Date endTime) {
        //查询当前用户角色信息
        LambdaQueryWrapper<SysUserRole> q = new LambdaQueryWrapper<>();
        q.eq(SysUserRole::getUserId,userId);
        List<SysUserRole> sysUserRole = sysUserRoleMapper.selectList(q);
        String adminFlag = null;
        for (SysUserRole role : sysUserRole) {
            if (role.getRoleId() == 1) {
                adminFlag = "Y";
                break;
            }
            adminFlag = "N";
        }
        if (adminFlag.equals(YesOrNo.YES)) {
            //超级管理员查看全部待审批数据
            return this.baseMapper.adminGetAllList(page, contentName, beginTime, endTime);
        }
        return this.baseMapper.getWaitForList(page, contentName, userId, beginTime, endTime);
    }

    @Override
    public Page<MyContentVO> getMyContentList(Page<MyContentVO> page, String contentName, Long userId) {

        //获取登录人昵称
        String nickName = userService.getById(userId).getNickName();

        return this.baseMapper.getMyContentList(page, contentName, nickName);
    }

    @Override
    public Page<ApplicationVO> getMyApplicationList(Page<ApplicationVO> page, String contentName, String userName, Date beginTime, Date endTime, Integer processStatus) {
        return this.baseMapper.getMyApplication(page, contentName, userName, beginTime, endTime, processStatus);
    }

    @Override
    public Page<ApplicationVO> getFinishList(Page<ApplicationVO> page, String contentName, Long userId, Date beginTime, Date endTime, Integer processStatus) {
        //查询当前登录人操作的审核历史记录
        List<Long> contentApproveIdsByUserId = this.baseMapper.getContentApproveIdsByUserId(userId);
        if (contentApproveIdsByUserId.isEmpty()) {
            contentApproveIdsByUserId.add(0L);
        }
        return this.baseMapper.getFinishList(page, contentName, contentApproveIdsByUserId, beginTime, endTime, processStatus);
    }

    @Override
    public Page<ApplicationVO> getReturnList(Page<ApplicationVO> page, String contentName, Long userID, Date beginTime, Date endTime) {
        return this.baseMapper.getReturnList(page, contentName, userID, beginTime, endTime);
    }
}
