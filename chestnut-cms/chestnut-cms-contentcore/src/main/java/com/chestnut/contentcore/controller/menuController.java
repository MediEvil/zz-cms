package com.chestnut.contentcore.controller;

import com.chestnut.common.domain.R;
import com.chestnut.common.i18n.I18nUtils;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.service.IMenuService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.system.domain.SysMenu;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysMenuService;
import com.chestnut.system.service.ISysPermissionService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system")
public class menuController {

    @Resource
    private ISysMenuService sysMenuService;
    @Resource
    private IMenuService menuService;
    @Resource
    private ISiteService siteService;


    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @Priv(type = AdminUserType.TYPE)
    @GetMapping("getRouters")
    public R<?> getRouters() {
        List<SysMenu> menus = this.sysMenuService.lambdaQuery().orderByAsc(SysMenu::getOrderNum).list();
        //获取当前用户所选站点
        CmsSite site = siteService.getCurrentSite(ServletUtils.getRequest());

        //获取当前登录用户菜单权限
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        List<String> permissions = loginUser.getPermissions();
        if (!permissions.contains(ISysPermissionService.ALL_PERMISSION)) {
            menus = menus.stream().filter(m -> {
                return StringUtils.isEmpty(m.getPerms()) || permissions.contains(m.getPerms());
            }).toList();
        }
        // 国际化翻译
        I18nUtils.replaceI18nFields(menus, LocaleContextHolder.getLocale());
        // 上下级关系处理
        menus = menuService.getChildPerms(menus, 0);
        return R.ok(menuService.buildRouters(menus,loginUser,site));
    }

}
