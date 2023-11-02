package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import com.chestnut.contentcore.perms.ApprovePriv;
import com.chestnut.contentcore.service.IApproveStepsService;
import com.chestnut.common.domain.R;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Objects;


@Priv(type = AdminUserType.TYPE, value = ApprovePriv.WaitForApproveView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/waitForApprove")
public class WaitForApproveController extends BaseRestController {

    private final IApproveStepsService approveStepsService;

    private final IContentApproveService contentApproveService;

    /**
     * 获取待办事项列表数据
     *
     * @param contentName
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ApprovePriv.WaitForApproveView)
    @GetMapping("/list")
    public R<?> list(@RequestParam(value = "contentName",required = false) String contentName){
        PageRequest pageRequest = this.getPageRequest();
        Long userId = StpAdminUtil.getLoginUser().getUserId();
        Page<WaitForApproveDTO> waitForApproveList = approveStepsService.getWaitForApproveList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()), contentName, userId);
        List<WaitForApproveDTO> records = waitForApproveList.getRecords();
        return bindDataTable(records, waitForApproveList.getTotal());
    }

    @Priv(type = AdminUserType.TYPE,value = ApprovePriv.WaitForApproveDoApprove)
    @PostMapping("/doApprove")
    public R<?> doApprove(@RequestBody WaitForApproveDTO dto) throws TemplateException, IOException {
        dto.setOperator(StpAdminUtil.getLoginUser());
        if (dto.getOpe() == 2 && Objects.isNull(dto.getRemark())){
            return R.fail("驳回原因不可为空");
        }
        contentApproveService.doApprove(dto);
        return R.ok();
    }



}
