package com.chestnut.contentcore.controller;

import com.chestnut.common.domain.R;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.domain.CmsInformationDisclosureStyle;
import com.chestnut.contentcore.domain.dto.InformationDisclosureStyleDTO;
import com.chestnut.contentcore.perms.InformationDisclosurePriv;
import com.chestnut.contentcore.service.InformationDisclosureStyleService;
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
@RequestMapping("/cms/informationDisclosure/style")
public class StyleController extends BaseRestController {

    private final InformationDisclosureStyleService styleService;

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.StyleView)
    @GetMapping("/getStyle")
    public R<?> getStyle() {

        List<CmsInformationDisclosureStyle> list = styleService.list();
        CmsInformationDisclosureStyle style = list.get(0);

        return R.ok(style);

    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.StyleEdit)
    @Log(title = "修改样式", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editNode(@RequestBody InformationDisclosureStyleDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        styleService.editStyle(dto);

        return R.ok();
    }

}
