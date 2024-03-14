package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.dto.BatchApproveDTO;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.ApproveTrackVO;
import com.chestnut.contentcore.domain.vo.MyContentVO;
import com.chestnut.contentcore.domain.vo.WaitForApproveVO;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.mapper.CmsApproveNodeMapper;
import com.chestnut.contentcore.perms.ApprovePriv;
import com.chestnut.contentcore.service.IApproveNodeService;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Priv(type = AdminUserType.TYPE, value = ApprovePriv.WaitForApproveView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/todo")
public class TodoController extends BaseRestController {

    private final IApproveNodeService approveNodeService;

    private final IContentApproveService contentApproveService;

    private final IContentApproveHistoryService contentApproveHistoryService;

    @Resource
    private CmsApproveNodeMapper cmsApproveNodeMapper;

    /**
     * 获取待办事项列表数据
     *
     * @param contentName
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.WaitForApproveView)
    @GetMapping("/list")
    public R<?> getWaitForApproveList(@RequestParam(value = "contentName", required = false) String contentName,
                                      @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                                      @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pageRequest = this.getPageRequest();
        Long userId = StpAdminUtil.getLoginUser().getUserId();
        Page<WaitForApproveVO> waitForApproveList = approveNodeService.getWaitForApproveList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, userId, beginTime, endTime);
        List<WaitForApproveVO> records = waitForApproveList.getRecords();
        return bindDataTable(records, waitForApproveList.getTotal());
    }

    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveManagementView)
    @GetMapping("/approveManagementList")
    public R<?> getApproveManagementList(@RequestParam(value = "contentName", required = false) String contentName,
                                         @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                                         @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pageRequest = this.getPageRequest();
        Page<WaitForApproveVO> waitForApproveVOPage = cmsApproveNodeMapper.adminGetAllList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, beginTime, endTime);
        List<WaitForApproveVO> records = waitForApproveVOPage.getRecords();
        return bindDataTable(records, waitForApproveVOPage.getTotal());
    }

    /**
     * 我的信息列表查询接口
     *
     * @param contentName
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.MyContentView)
    @GetMapping("/myContentList")
    public R<?> getMyContentList(@RequestParam(value = "contentName", required = false) String contentName) {
        PageRequest pageRequest = this.getPageRequest();
        Long userId = StpAdminUtil.getLoginUser().getUserId();
        Page<MyContentVO> myContentList = approveNodeService.getMyContentList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, userId);
        List<MyContentVO> records = myContentList.getRecords();
        return bindDataTable(records, myContentList.getTotal());
    }

    /**
     * 我的申请列表
     *
     * @param contentName
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.MyApplicationView)
    @GetMapping("/myApplication")
    public R<?> getMyApplicationList(@RequestParam(value = "contentName", required = false) String contentName,
                                     @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                                     @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime,
                                     @RequestParam(value = "processStatus", required = false) Integer processStatus) {
        PageRequest pageRequest = this.getPageRequest();
        String username = StpAdminUtil.getLoginUser().getUsername();
        Page<ApplicationVO> myApplicationList = approveNodeService.getMyApplicationList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, username, beginTime, endTime, processStatus);
        List<ApplicationVO> records = myApplicationList.getRecords();
        return bindDataTable(records, myApplicationList.getTotal());
    }

    /**
     * 已办事项列表
     *
     * @param contentName
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.FinishView)
    @GetMapping("/finishApprove")
    public R<?> getFinishList(@RequestParam(value = "contentName", required = false) String contentName,
                              @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                              @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime,
                              @RequestParam(value = "processStatus", required = false) Integer processStatus) {
        PageRequest pageRequest = this.getPageRequest();
        Long userId = StpAdminUtil.getLoginUser().getUserId();
        Page<ApplicationVO> finishList = approveNodeService.getFinishList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, userId, beginTime, endTime, processStatus);
        List<ApplicationVO> records = finishList.getRecords();
        return bindDataTable(records, finishList.getTotal());
    }

    /**
     * 退回事项列表
     *
     * @param contentName
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.ReturnView)
    @GetMapping("/returnApprove")
    public R<?> getReturnList(@RequestParam(value = "contentName", required = false) String contentName,
                              @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                              @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pageRequest = this.getPageRequest();
        Long userId = StpAdminUtil.getLoginUser().getUserId();
        Page<ApplicationVO> returnList = approveNodeService.getReturnList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, userId, beginTime, endTime);
        List<ApplicationVO> records = returnList.getRecords();
        return bindDataTable(records, returnList.getTotal());
    }

    /**
     * 申请退回
     *
     * @param dtos
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @PostMapping("/applyReturn")
    @ResponseBody
    public R<?> applyReturn(@RequestBody List<ContentApproveDTO> dtos) {
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        List<ContentApproveDTO> applyReturnList = new ArrayList<>();
        //验证当前申请记录状态
        dtos.forEach(dto -> {
            CmsContentApprove byId = contentApproveService.getById(dto.getContentApproveId());
            CmsContentApproveHistory history = contentApproveHistoryService.getById(byId.getLastHistoryId());
            if (!byId.getProcessStatus().equals(ApproveProcessStatus.FINISH.getValue()) && !byId.getProcessStatus().equals(ApproveProcessStatus.RETURNAPPLICATION.getValue()) && history.getApproveLevel() != 0) {
                applyReturnList.add(dto);
            }
        });

        contentApproveService.applyReturn(applyReturnList, loginUser);

        return R.ok(applyReturnList.size());

    }

    /**
     * 流程跟踪
     *
     * @param contentApproveId
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/approveTrack")
    @ResponseBody
    public R<?> getApproveTrack(@RequestParam("contentApproveId") Long contentApproveId) {

        ApproveTrackVO approveTrack = contentApproveService.getApproveTrack(contentApproveId);
        return R.ok(approveTrack);

    }

    /**
     * 获取审批操作
     *
     * @param contentApproveId
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/approveInfo")
    public R<?> getContentApproveInfo(@RequestParam("contentApproveId") Long contentApproveId) {

        return R.ok(contentApproveService.getContentApproveInfo(contentApproveId));

    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getCanApproveUserOrRole")
    public R<?> getCanApproveUserOrRole(@RequestParam("approveId") Long approveId,
                                        @RequestParam("approveLevel") Integer approveLevel,
                                        @RequestParam("catalogId") Long catalogId) {
        return R.ok(contentApproveService.getUserAndRoleByNode(approveId, approveLevel, catalogId));
    }


    /**
     * 获取对应节点下的用户
     *
     * @param contentApproveId
     * @param nodeLevel
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getNodeUser")
    public R<?> getNodeUser(@RequestParam("contentApproveId") Long contentApproveId,
                            @RequestParam("nodeLevel") Integer nodeLevel) {

        return R.ok(contentApproveService.getNodeUser(contentApproveId, nodeLevel));

    }


    /**
     * 审批处理
     *
     * @param dto
     * @return
     * @throws TemplateException
     * @throws IOException
     */
    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.WaitForApproveDoApprove)
    @PostMapping("/doApprove")
    public R<?> doApprove(@RequestBody ContentApproveDTO dto) throws TemplateException, IOException {
        dto.setOperator(StpAdminUtil.getLoginUser());

        contentApproveService.doApprove(dto);
        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE)
    @PostMapping("/batchApprove")
    public R<?> batchApprove(@RequestBody BatchApproveDTO dto) {
        dto.setOperator(StpAdminUtil.getLoginUser());
        contentApproveService.batchApprove(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.WaitForApproveDoApprove)
    @PostMapping("/doApproveNew")
    public R<?> doApproveNew(@RequestBody ContentApproveDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        contentApproveService.doApproveNew(dto);

        return R.ok();
    }



}
