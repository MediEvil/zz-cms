package com.chestnut.contentcore.service;

import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.system.domain.SysMenu;
import com.chestnut.system.domain.vo.RouterVO;

import java.util.List;

public interface IMenuService {

    /**
     * 构建前端路由所需要的菜单
     *
     * @param menus
     *            菜单列表
     * @return 路由列表
     */
    List<RouterVO> buildRouters(List<SysMenu> menus, LoginUser user, CmsSite site);

    List<SysMenu> getChildPerms(List<SysMenu> list, int parentId);

}
