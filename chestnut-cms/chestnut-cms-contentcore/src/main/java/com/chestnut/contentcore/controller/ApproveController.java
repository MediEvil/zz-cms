package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.domain.dto.ApproveStepsDTO;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.perms.ApprovePriv;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.IApproveStepsService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.common.domain.R;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.domain.SysUser;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysRoleService;
import com.chestnut.system.service.ISysUserService;
import com.chestnut.system.validator.LongId;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/approve")
public class ApproveController extends BaseRestController {

    @Resource
    private IApproveService approveService;

    @Resource
    private IContentApproveService contentApproveService;

    @Resource
    private IApproveStepsService approveStepsService;

    @Resource
    private ISysUserService sysUserService;

    @Resource
    private ISysRoleService sysRoleService;

    /**
     * 查询流程数据列表
     *
     * @param approveName
     * @param approveLevel
     * @param status
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveView)
    @GetMapping("/list")
    public R<?> list(@RequestParam(value = "approveName", required = false) String approveName,
                     @RequestParam(value = "approveLevel", required = false) Integer approveLevel,
                     @RequestParam(value = "status", required = false) Integer status){
        PageRequest pageRequest = this.getPageRequest();
        LambdaQueryWrapper<CmsApprove> q = new LambdaQueryWrapper<>();
        q.eq(StringUtils.isNotEmpty(approveName),CmsApprove::getApproveName,approveName);
        q.eq(Objects.nonNull(approveLevel),CmsApprove::getApproveLevel,approveLevel);
        q.eq(Objects.nonNull(status),CmsApprove::getStatus,status);
        Page<CmsApprove> page = approveService.page(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize(), true), q);
        List<CmsApprove> list = page.getRecords();
        return this.bindDataTable(list,page.getTotal());
    }


    /**
     * 用户选择下拉选
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/userList")
    public R<?> getUserList(@RequestParam(value = "nickName",required = false) String nickName){
        PageRequest pageRequest = this.getPageRequest();
        LambdaQueryWrapper<SysUser> uq = new LambdaQueryWrapper<>();
        uq.like(StringUtils.isNotEmpty(nickName),SysUser::getNickName,nickName);
        Page<SysUser> page = sysUserService.page(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize(), true),uq);
        List<SysUser> records = page.getRecords();
        return this.bindDataTable(records, page.getTotal());
    }

    /**
     * 角色选择下拉选
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/roleList")
    public R<?> getRoleList(@RequestParam(value = "roleName",required = false)String roleName){
        PageRequest pageRequest = this.getPageRequest();
        LambdaQueryWrapper<SysRole> rq = new LambdaQueryWrapper<>();
        rq.like(StringUtils.isNotEmpty(roleName),SysRole::getRoleName,roleName);
        Page<SysRole> page = sysRoleService.page(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize(), true),rq);
        List<SysRole> records = page.getRecords();
        return this.bindDataTable(records, page.getTotal());

    }

    /**
     * 新增流程
     *
     * @param approveDTO
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveViewAdd)
    @Log(title = "新增流程", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> addApprove(@RequestBody ApproveDTO approveDTO) {
        approveDTO.setCreateBy(StpAdminUtil.getLoginUser().getUsername());
        int i = this.approveService.addApprove(approveDTO);
        if (i < 1){
            return R.fail("新增失败");
        }
        return R.ok();
    }


    /**
     * 冻结流程
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.ApproveViewFreeze)
    @Log(title = "冻结流程", businessType = BusinessType.UPDATE)
    @PutMapping("/freeze")
    public R<?> freezeApprove(@RequestBody ApproveDTO dto){
        dto.setCreateBy(StpAdminUtil.getLoginUser().getUsername());
        //查询该流程是否在使用中
        LambdaQueryWrapper<CmsContentApprove> q = new LambdaQueryWrapper<>();
        q.eq(CmsContentApprove::getApproveId,dto.getId());
        q.eq(CmsContentApprove::getStatus, ContentApproveStatus.WAITAPPROVED.getValue());
        long count = contentApproveService.count(q);
        if (count > 0){
            return R.fail("当前流程正在进行，不可冻结");
        }
        int freeze = this.approveService.freeze(dto);
        if (freeze < 1){
            return R.fail("操作失败");
        }
        return R.ok();
    }

    /**
     * 删除流程
     * @param approveId
     * @return
     */
    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.ApproveViewDelete)
    @Log(title = "删除流程", businessType = BusinessType.DELETE)
    @DeleteMapping("/{approveId}")
    public R<?> deleteApprove(@PathVariable("approveId") @LongId Long approveId) {
        //查询该流程是否使用过
        LambdaQueryWrapper<CmsContentApprove> q = new LambdaQueryWrapper<>();
        q.eq(CmsContentApprove::getApproveId,approveId);
        long contentCount = contentApproveService.count(q);
        if (contentCount > 0){
            return R.fail("当前流程已被使用，不可删除");
        }
        //删除流程
        boolean b = approveService.removeApprove(approveId);
        if (!b){
            return R.fail("操作失败");
        }
        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.ApproveViewEdit)
    @Log(title = "修改流程", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public R<?> editApprove(@RequestBody ApproveDTO dto){
        dto.setCreateBy(StpAdminUtil.getLoginUser().getUsername());
        //查询该流程是否在使用中
        LambdaQueryWrapper<CmsContentApprove> q = new LambdaQueryWrapper<>();
        q.eq(CmsContentApprove::getApproveId,dto.getId());
        q.eq(CmsContentApprove::getStatus, ContentApproveStatus.WAITAPPROVED.getValue());
        long count = contentApproveService.count(q);
        if (count > 0){
            return R.fail("当前流程正在进行，不可修改");
        }
        //修改流程
        if (approveService.editApprove(dto) == 0){
            return R.fail("操作失败");
        }
        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.ApproveViewEdit)
    @GetMapping("/{approveId}")
    @ResponseBody
    public R<?> getInfo(@PathVariable("approveId") @LongId Long approveId){
        //查询流程信息
        CmsApprove cmsApprove = approveService.getById(approveId);
        ApproveDTO approveDTO = ApproveDTO.newInstance(cmsApprove);
        //查询流程步骤信息
        List<ApproveStepsDTO> approveStepInfo = approveStepsService.getApproveStepInfo(approveId);
        approveDTO.setApproveStepsDTOList(approveStepInfo);

        return R.ok(approveDTO);

    }



}
