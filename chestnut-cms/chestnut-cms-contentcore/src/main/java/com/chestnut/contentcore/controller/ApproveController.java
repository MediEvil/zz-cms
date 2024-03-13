package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.ApproveBindDTO;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.domain.dto.ApproveNodeDTO;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.ApproveDetailVO;
import com.chestnut.contentcore.domain.vo.CmsApproveObjectVO;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.enums.ApproveStatus;
import com.chestnut.contentcore.enums.ApproveUserType;
import com.chestnut.contentcore.perms.ApprovePriv;
import com.chestnut.contentcore.service.IApproveNodeService;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.domain.SysUser;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysRoleService;
import com.chestnut.system.service.ISysUserService;
import com.chestnut.system.validator.LongId;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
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
    private IApproveNodeService approveNodeService;
    @Resource
    private ISysUserService sysUserService;

    @Resource
    private ISysRoleService sysRoleService;

    @Resource
    private ICatalogService catalogService;

    /**
     * 查询流程数据列表
     * @param approveName
     * @param status
     * @param beginTime
     * @param endTime
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveView)
    @GetMapping("/list")
    public R<?> list(@RequestParam(value = "approveName", required = false) String approveName,
                     @RequestParam(value = "status", required = false) Integer status,
                     @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                     @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pageRequest = this.getPageRequest();
        LambdaQueryWrapper<CmsApprove> q = new LambdaQueryWrapper<>();
        q.eq(StringUtils.isNotEmpty(approveName), CmsApprove::getApproveName, approveName)
                .eq(Objects.nonNull(status), CmsApprove::getStatus, status)
                .ge(beginTime != null, CmsApprove::getCreateTime, beginTime)
                .le(endTime != null, CmsApprove::getCreateTime, endTime);
        Page<CmsApprove> page = approveService.page(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize(), true), q);
        List<CmsApprove> list = page.getRecords();
        //查询流程的申请数量
        list.forEach(cmsApprove -> {
            LambdaQueryWrapper<CmsContentApprove> cs = new LambdaQueryWrapper<>();
            cs.eq(CmsContentApprove::getApproveId, cmsApprove.getId());
            cmsApprove.setApplyNum(contentApproveService.count(cs));
        });
        return this.bindDataTable(list,page.getTotal());
    }


    /**
     * 用户选择下拉选
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/userList")
    public R<?> getUserList(@RequestParam(value = "userName", required = false) String userName) {
        PageRequest pageRequest = this.getPageRequest();
        LambdaQueryWrapper<SysUser> uq = new LambdaQueryWrapper<>();
        uq.like(StringUtils.isNotEmpty(userName), SysUser::getUserName, userName);
        Page<SysUser> page = sysUserService.page(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize(), true),uq);
        List<SysUser> records = page.getRecords();
        List<CmsApproveObjectVO> approveObjectVOList = new ArrayList<>();
        records.forEach(sysUser -> {
            CmsApproveObjectVO cmsApproveObjectVO = CmsApproveObjectVO.builder().objectId(sysUser.getUserId()).objectName(sysUser.getUserName()).objectType(ApproveUserType.USER.getValue()).build();
            approveObjectVOList.add(cmsApproveObjectVO);
        });
        return this.bindDataTable(approveObjectVOList, page.getTotal());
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
        List<CmsApproveObjectVO> approveObjectVOList = new ArrayList<>();
        records.forEach(sysRole -> {
            CmsApproveObjectVO cmsApproveObjectVO = CmsApproveObjectVO.builder().objectId(sysRole.getRoleId()).objectName(sysRole.getRoleName()).objectType(ApproveUserType.ROLE.getValue()).build();
            approveObjectVOList.add(cmsApproveObjectVO);
        });
        return this.bindDataTable(approveObjectVOList, page.getTotal());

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
        approveDTO.setOperator(StpAdminUtil.getLoginUser());
        int i = this.approveService.addApprove(approveDTO);
        if (i < 1){
            return R.fail("新增失败");
        }
        return R.ok();
    }


    /**
     * 冻结流程
     * todo：确认不需要后删除
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.ApproveViewFreeze)
    @Log(title = "冻结流程", businessType = BusinessType.UPDATE)
    @PutMapping("/freeze")
    public R<?> freezeApprove(@RequestBody ApproveDTO dto){
        dto.setOperator(StpAdminUtil.getLoginUser());
        //查询该流程是否在使用中
        LambdaQueryWrapper<CmsContentApprove> q = new LambdaQueryWrapper<>();
        q.eq(CmsContentApprove::getApproveId,dto.getId());
        q.eq(CmsContentApprove::getProcessStatus, ApproveProcessStatus.PROCESSING.getValue());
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
     * 切换状态
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveViewFreeze)
    @Log(title = "切换状态", businessType = BusinessType.UPDATE)
    @PutMapping("/statusSwitch")
    public R<?> statusSwitch(@RequestBody ApproveDTO dto) {
        dto.setOperator(StpAdminUtil.getLoginUser());
        int row = this.approveService.statusSwitch(dto);
        if (row < 1) {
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
        //查询该流程是否被绑定
        List<ApplicationVO> list = approveService.getCatalogByApproveId(approveId);
        if (!list.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            list.forEach(applicationVO -> {
                sb.append(applicationVO.getCatalogName() + "/" + applicationVO.getSiteName() + ",");
            });
            return R.fail("当前流程已被绑定，需解绑后再删除，绑定栏目为：" + sb);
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
        dto.setOperator(StpAdminUtil.getLoginUser());
        //查询该流程是否在使用中
        LambdaQueryWrapper<CmsContentApprove> q = new LambdaQueryWrapper<>();
        q.eq(CmsContentApprove::getApproveId,dto.getId());
        q.eq(CmsContentApprove::getProcessStatus, ApproveProcessStatus.PROCESSING.getValue());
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

    /**
     * 获取流程详情
     *
     * @param approveId
     * @return
     */
    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.ApproveViewEdit)
    @GetMapping("/{approveId}")
    @ResponseBody
    public R<?> getInfo(@PathVariable("approveId") @LongId Long approveId){
        //查询流程信息
        CmsApprove cmsApprove = approveService.getById(approveId);

        return R.ok(cmsApprove);

    }

    /**
     * 获取流程节点详情
     *
     * @param approveId
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveNodeView)
    @GetMapping("/getNode/{approveId}")
    @ResponseBody
    public R<?> getApproveNodeDetail(@PathVariable("approveId") @LongId Long approveId) {

        //验证当前流程状态
        CmsApprove approve = approveService.getById(approveId);
        if (approve.getStatus().equals(ApproveStatus.ENABLE)) {
            return R.fail("当前流程禁用后，才可修改节点信息");
        }

        LambdaQueryWrapper<CmsApproveNode> sq = new LambdaQueryWrapper<>();
        sq.eq(CmsApproveNode::getApproveId, approveId)
                .orderByAsc(CmsApproveNode::getNodeLevel);
        List<CmsApproveNode> nodeList = approveNodeService.list(sq);

        return R.ok(nodeList);
    }

    /**
     * 修改节点信息接口
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @PostMapping("/editNode")
    @ResponseBody
    public R<?> editNode(@RequestBody ApproveNodeDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        CmsApproveNode cmsApproveNode = new CmsApproveNode();
        BeanUtils.copyProperties(dto, cmsApproveNode);
        cmsApproveNode.updateBy(dto.getOperator().getUsername());

        approveNodeService.updateById(cmsApproveNode);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE)
    @DeleteMapping("/deleteNode/{nodeId}")
    @ResponseBody
    public R<?> deleteNode(@PathVariable("nodeId") Long nodeId) {

        LoginUser loginUser = StpAdminUtil.getLoginUser();

        approveNodeService.deleteApproveNode(nodeId, loginUser);

        return R.ok();
    }

    /**
     * 新增节点信息接口
     *
     * @param steps
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @PutMapping("/addNode")
    @ResponseBody
    public R<?> addNode(@RequestBody List<CmsApproveNode> steps) {

        LoginUser loginUser = StpAdminUtil.getLoginUser();

        approveNodeService.addApproveNode(steps, loginUser);

        return R.ok();
    }

    /**
     * 查询绑定流程详情接口
     *
     * @param id
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getApproveDetail")
    @ResponseBody
    public R<?> getApproveDetail(@RequestParam("id") Long id) {

        ApproveDetailVO catalogOrSiteApproveDetail = approveService.getCatalogOrSiteApproveDetail(id);

        return R.ok(catalogOrSiteApproveDetail);

    }

    @Priv(type = AdminUserType.TYPE)
    @PostMapping("/bindApprove")
    @ResponseBody
    //todo: 这一部分应该合并到catalogController中
    public R<?> bindApprove(@RequestBody ApproveBindDTO dto) {

        LoginUser loginUser = StpAdminUtil.getLoginUser();
        dto.setOperator(loginUser);
        approveService.bindApprove(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getApproveByCatalogId/{catalogId}")
    @ResponseBody
    public R<?> getApproveByCatalogId(@PathVariable("catalogId") @LongId Long catalogId) {

        CmsCatalog catalog = catalogService.getById(catalogId);
        return R.ok(catalog.getApproveFlag());

    }






}
