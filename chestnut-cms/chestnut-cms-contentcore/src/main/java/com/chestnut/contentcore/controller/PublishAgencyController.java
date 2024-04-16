package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chestnut.common.domain.R;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.CmsInformationDisclosurePublishAgency;
import com.chestnut.contentcore.domain.CmsInformationDisclosureThemeClassification;
import com.chestnut.contentcore.domain.dto.InformationDisclosurePublishAgencyDTO;
import com.chestnut.contentcore.perms.InformationDisclosurePriv;
import com.chestnut.contentcore.service.InformationDisclosurePublishAgencyService;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.validator.LongId;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.InformationDisclosureView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/informationDisclosure/publishAgency")
public class PublishAgencyController extends BaseRestController {

    private final InformationDisclosurePublishAgencyService publishAgencyService;

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.PublishAgencyView)
    @GetMapping("/list")
    public R<?> getList(@RequestParam(value = "keyWord", required = false) String keyWord) {
        LambdaQueryWrapper<CmsInformationDisclosurePublishAgency> cc = new LambdaQueryWrapper<>();
        cc.like(StringUtils.isNotEmpty(keyWord), CmsInformationDisclosurePublishAgency::getAgencyName, keyWord)
                .orderByDesc(CmsInformationDisclosurePublishAgency::getCreateTime);
        List<CmsInformationDisclosurePublishAgency> list = publishAgencyService.list(cc);

        return this.bindDataTable(list);
    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getTreeData")
    public R<?> getTreeData(){
        List<CmsInformationDisclosurePublishAgency> list = publishAgencyService.list();
        List<TreeNode<String>> treeData = publishAgencyService.buildNodeTreeData(list);
        return R.ok(Map.of("rows", treeData));
    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.PublishAgencyAdd)
    @Log(title = "新增发布机构", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> addNode(@RequestBody @Validated InformationDisclosurePublishAgencyDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        publishAgencyService.addPublishAgency(dto);

        return R.ok();

    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getInfo/{publishAgencyId}")
    public R<?> getNodeInfo(@PathVariable("publishAgencyId") @LongId Long publishAgencyId) {

        CmsInformationDisclosurePublishAgency byId = publishAgencyService.getById(publishAgencyId);
        if (!byId.getParentId().equals(0L)){
            CmsInformationDisclosurePublishAgency parent = publishAgencyService.getById(byId.getParentId());
            byId.setParentName(parent.getAgencyName());
        }

        return R.ok(byId);

    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.PublishAgencyEdit)
    @Log(title = "修改发布机构", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editNode(@RequestBody @Validated InformationDisclosurePublishAgencyDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        publishAgencyService.editPublishAgency(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.PublishAgencyDelete)
    @Log(title = "删除发布机构", businessType = BusinessType.DELETE)
    @DeleteMapping("/{publishAgencyId}")
    public R<?> deleteNode(@PathVariable("publishAgencyId") @LongId Long publishAgencyId) {

        publishAgencyService.removeById(publishAgencyId);

        return R.ok();

    }

}
