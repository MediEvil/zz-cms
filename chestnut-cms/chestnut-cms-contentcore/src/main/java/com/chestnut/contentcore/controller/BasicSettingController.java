package com.chestnut.contentcore.controller;

import com.chestnut.common.domain.R;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.domain.CmsInformationDisclosureBasicSetting;
import com.chestnut.contentcore.domain.dto.InformationDisclosureBasicSettingDTO;
import com.chestnut.contentcore.perms.InformationDisclosurePriv;
import com.chestnut.contentcore.service.InformationDisclosureBasicSettingService;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.InformationDisclosureView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/informationDisclosure/basicSetting")
public class BasicSettingController extends BaseRestController {

    private final InformationDisclosureBasicSettingService basicSettingService;

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.BasicSettingView)
    @GetMapping("/getBasicSetting")
    public R<?> getBasicSetting() {

        List<CmsInformationDisclosureBasicSetting> list = basicSettingService.list();
        CmsInformationDisclosureBasicSetting cmsInformationDisclosureBasicSetting = list.get(0);

        return R.ok(cmsInformationDisclosureBasicSetting);

    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.BasicSettingEdit)
    @Log(title = "修改基础配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editBasicSetting(@RequestBody InformationDisclosureBasicSettingDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        basicSettingService.editBasicSetting(dto);

        return R.ok();

    }

}
