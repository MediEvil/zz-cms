package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chestnut.common.log.annotation.Log;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.domain.dto.CopyAuthDTO;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.system.security.StpAdminUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import com.chestnut.common.log.enums.BusinessType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.chestnut.contentcore.domain.CmsCopyAuth;
import com.chestnut.contentcore.service.ICmsCopyAuthService;

import java.util.List;


/**
 * 记录共享和接受站点Controller
 * 
 * @author chestnut
 * @date 2023-11-17
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/contentcore/copyAuth")
public class CmsCopyAuthController extends BaseRestController
{

    private final ICmsCopyAuthService cmsCopyAuthService;



    /**
     * 根据当前栏目查询出当前栏目已经共享或接受的站点
     */
    @GetMapping(value = "/{catalogId}/{type}")
    public R<?> getInfoBySourceCatalogID(@PathVariable("catalogId") Long id,@PathVariable("type") String type)
    {
        List<CmsCopyAuth> list = cmsCopyAuthService.lambdaQuery()
                .eq(CmsCopyAuth::getSourceCatalogId, id)
                .eq(CmsCopyAuth::getShareAndAcceptType, type)
                .eq(CmsCopyAuth::getEnabledFlag, Status.ENABLE.getValue()).list();
        return R.ok(list);
    }

    /**
     * 获取记录共享和接受站点详细信息
     */
    @GetMapping(value = "/{id}")
    public R<?> getInfo(@PathVariable("id") Long id)
    {
        return R.ok(cmsCopyAuthService.selectCmsCopyAuthById(id));
    }

    /**
     * 变更记录共享和接受站点
     */
    @Log(title = "记录共享和接受站点", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> add(@RequestBody CopyAuthDTO copyAuthDTO)
    {
        CmsCopyAuth cmsCopyAuth = new CmsCopyAuth();
        cmsCopyAuth.setSourceCatalogId(copyAuthDTO.getSourceCatalogId());
        cmsCopyAuth.setShareAndAcceptType(copyAuthDTO.getShareAndAcceptType());
        cmsCopyAuth.setCreateBy(StpAdminUtil.getLoginUser().getUsername());
        cmsCopyAuth.setUpdateBy(StpAdminUtil.getLoginUser().getUsername());
        return R.ok(cmsCopyAuthService.resettingCmsCopyAuth(cmsCopyAuth,copyAuthDTO.getIds()));
    }




}
