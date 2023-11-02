package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.ContentApproveHistoryDTO;
import com.chestnut.contentcore.perms.ApprovePriv;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.common.domain.R;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Priv(type = AdminUserType.TYPE, value = ApprovePriv.ApproveHistoryView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/approveHistory")
public class ApproveHistoryController extends BaseRestController {

    private final IContentApproveHistoryService contentApproveHistoryService;

    private final IContentApproveService contentApproveService;

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/list")
    public R<?> list(@RequestParam(value = "contentName",required = false) String contentName){
        String username = StpAdminUtil.getLoginUser().getUsername();
        PageRequest pageRequest = this.getPageRequest();
        Page<ContentApproveDTO> page = contentApproveService.getContentApproveHistoryList(new Page<>(pageRequest.getPageNumber(), pageRequest.getPageSize()),contentName,username);
        List<ContentApproveDTO> records = page.getRecords();
        records.forEach(contentApproveDTO -> {
            List<ContentApproveHistoryDTO> contentStepsList = contentApproveHistoryService.getContentStepsList(contentApproveDTO.getId());
            contentApproveDTO.setHistoryList(contentStepsList);
        });
        return this.bindDataTable(records, page.getTotal());
    }

}
