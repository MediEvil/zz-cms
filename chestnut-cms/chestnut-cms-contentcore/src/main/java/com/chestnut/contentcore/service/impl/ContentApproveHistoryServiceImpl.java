package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.enums.ApproveUserType;
import com.chestnut.contentcore.mapper.CmsContentApproveHistoryMapper;
import com.chestnut.contentcore.service.IApproveNodeDetailService;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.domain.SysUser;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.service.ISysRoleService;
import com.chestnut.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ContentApproveHistoryServiceImpl extends ServiceImpl<CmsContentApproveHistoryMapper, CmsContentApproveHistory> implements IContentApproveHistoryService {

    private final IApproveNodeDetailService approveNodeDetailService;

    private final ISysRoleService roleService;

    private final ISysUserService userService;

    @Override
    public Set<Long> getCanApproveUserIds(Long approveId, Integer nodeLevel, Long catalogId) {
        List<CmsApproveNodeDetail> cmsApproveDetail = approveNodeDetailService.getCmsApproveDetail(approveId, nodeLevel, catalogId);
        Set<Long> idList = new HashSet<>();
        cmsApproveDetail.forEach(cmsApproveNodeDetail -> {
            if (cmsApproveNodeDetail.getObjectType().equals(ApproveUserType.USER.getValue())) {
                idList.add(cmsApproveNodeDetail.getObjectId());
            }
            else {
                idList.addAll(this.getNodeUserByRoleId(cmsApproveNodeDetail));
            }
        });
        return idList;
    }

    @Override
    public List<Long> getNodeUserByRoleId(CmsApproveNodeDetail cmsApproveNodeDetail) {
        SysRole byId = roleService.getById(cmsApproveNodeDetail.getObjectId());
        //获取发起申请人的部门
        LambdaQueryWrapper<SysUser> sl = new LambdaQueryWrapper<>();
        sl.eq(SysUser::getUserName, cmsApproveNodeDetail.getCreateBy());
        SysUser createBy = userService.getOne(sl);
        if (cmsApproveNodeDetail.getSameDeptFlag().equals(YesOrNo.YES) && !byId.getRoleName().endsWith("网站管理员")) {
            return roleService.getUserIdByRoleID(byId.getRoleId(), createBy.getDeptId());
        }
        else {
            return roleService.getUserIdByRoleID(byId.getRoleId(), null);
        }

    }


}
