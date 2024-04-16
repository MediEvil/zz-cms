package com.chestnut.contentcore.controller;

import com.chestnut.common.domain.R;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.domain.CmsInformationDisclosureThemeClassification;
import com.chestnut.contentcore.domain.dto.InformationDisclosureThemeClassificationDTO;
import com.chestnut.contentcore.perms.InformationDisclosurePriv;
import com.chestnut.contentcore.service.InformationDisclosureThemeClassificationService;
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
import org.springframework.web.bind.annotation.RestController;


import java.util.List;
import java.util.Map;

@Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.InformationDisclosureView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/informationDisclosure/theme")
public class ThemeClassificationController extends BaseRestController {

    private final InformationDisclosureThemeClassificationService themeClassificationService;

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.ThemeClassificationView)
    @GetMapping("/list")
    public R<?> getList() {

        List<CmsInformationDisclosureThemeClassification> list = themeClassificationService.list();

        return this.bindDataTable(list);

    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.ThemeClassificationAdd)
    @Log(title = "新增主题分类", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> addTheme(@RequestBody @Validated InformationDisclosureThemeClassificationDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        themeClassificationService.addTheme(dto);

        return R.ok();
    }


    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getInfo/{themeId}")
    public R<?> getNodeInfo(@PathVariable("themeId") @LongId Long themeId) {

        CmsInformationDisclosureThemeClassification byId = themeClassificationService.getById(themeId);
        if (!byId.getParentId().equals(0L)){
            CmsInformationDisclosureThemeClassification parent = themeClassificationService.getById(byId.getParentId());
            byId.setParentName(parent.getThemeName());
        }

        return R.ok(byId);

    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getTreeData")
    public R<?> getTreeData(){
        List<CmsInformationDisclosureThemeClassification> list = themeClassificationService.list();
        List<TreeNode<String>> treeData = themeClassificationService.buildNodeTreeData(list);
        return R.ok(Map.of("rows", treeData));
    }


    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.ThemeClassificationEdit)
    @Log(title = "修改主题分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editTheme(@RequestBody @Validated InformationDisclosureThemeClassificationDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        themeClassificationService.editTheme(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.ThemeClassificationDelete)
    @Log(title = "删除主题分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{themeId}")
    public R<?> deleteNode(@PathVariable("themeId") @LongId Long themeId) {

        themeClassificationService.removeById(themeId);

        return R.ok();

    }

}
