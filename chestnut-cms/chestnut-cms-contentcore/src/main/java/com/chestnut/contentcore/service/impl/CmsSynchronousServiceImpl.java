package com.chestnut.contentcore.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.R;
import com.chestnut.common.redis.RedisCache;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsCopyAuth;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.enums.ShareAndAcceptType;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.enums.SynchronousModeType;
import com.chestnut.contentcore.mapper.CmsCatalogMapper;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsCopyAuthService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.system.security.StpAdminUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.chestnut.contentcore.mapper.CmsSynchronousMapper;
import com.chestnut.contentcore.domain.CmsSynchronous;
import com.chestnut.contentcore.service.ICmsSynchronousService;

/**
 * 栏目同步关系Service业务层处理
 * 
 * @author chestnut
 * @date 2023-11-17
 */
@Service
@RequiredArgsConstructor
public class CmsSynchronousServiceImpl  extends ServiceImpl<CmsSynchronousMapper, CmsSynchronous> implements ICmsSynchronousService
{
    @Autowired
    private CmsSynchronousMapper cmsSynchronousMapper;

    private final ISiteService siteService;
    private final ICmsCopyAuthService cmsCopyAuthService;
    private final ICatalogService catalogService;

    private final CmsCatalogMapper catalogMapper;

    @Override
    public String addSynchronizationAttribute(List<Long> catalogIds, Long sourceCatalogId, String synchronousType, String synchronousMode) {

        // 查询源站点信息和源栏目信息
        CmsCatalog sourceCatalog = catalogService.getById(sourceCatalogId);  // 查询源栏目信息
        CmsSite sourceSite = siteService.getSite(sourceCatalog.getSiteId());  // 查询源站点信息
        // 构造同步信息对象
        CmsSynchronous cmsSynchronous = new CmsSynchronous();
        cmsSynchronous.setSourceSiteId(sourceSite.getSiteId());
        cmsSynchronous.setSourceSiteName(sourceSite.getName());
        cmsSynchronous.setSourceCatalogName(sourceCatalog.getName());
        cmsSynchronous.setSourceCatalogId(sourceCatalogId);
        cmsSynchronous.setSynchronousType(synchronousType);
        cmsSynchronous.setSynchronousMode(synchronousMode);


        // 查询目标站点是否具有拉取或呈送的权限
        List<CmsCopyAuth> copyAuthList = cmsCopyAuthService.lambdaQuery()
                .eq(CmsCopyAuth::getTargetSiteId, sourceSite.getSiteId())
                .eq(CmsCopyAuth::getEnabledFlag,Status.ENABLE.getValue())
                .in(CmsCopyAuth::getSourceCatalogId, catalogIds)
                .list();
        if(copyAuthList.isEmpty()){
            String str= synchronousMode.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())?"接收":"共享";
            return "当前操作缺少"+str+"权限";
        }
        // 过滤没有权限的目标栏目
        List<Long> validCatalogIds = new ArrayList<>();
        for (Long catalogId : catalogIds) {
            boolean isValid = false;
            for (CmsCopyAuth copyAuth : copyAuthList) {
                if (copyAuth.getSourceCatalogId().equals(catalogId)) {
                    if ((SynchronousModeType.FORWARD_OR_SEND.getValue().equals(synchronousMode)&& ShareAndAcceptType.ACCEPT.getValue().equals(copyAuth.getShareAndAcceptType())) ||
                            (SynchronousModeType.OBTAIN.getValue().equals(synchronousMode) && ShareAndAcceptType.SHARE.getValue().equals(copyAuth.getShareAndAcceptType()))) {
                        isValid = true;
                        break;
                    }else {
                        //没有权限直接报出目标站点没有权限
                        CmsCatalog catalog = catalogService.getById(catalogId);
                        String str= synchronousMode.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())?"接收":"共享";
                        return "当前操作缺少"+catalog.getName()+"栏目"+str+"权限";
                    }
                }
            }
            if (isValid) {
                validCatalogIds.add(catalogId);
            }
        }

        if (validCatalogIds.isEmpty()) {
            // 如果没有需要新增的数据，则直接返回成功
            return Status.ENABLE.getValue();
        }

        // 查询当前栏目全部的呈送或者拉取的数据
        List<CmsSynchronous> synchronousList = this.lambdaQuery()
                .eq(CmsSynchronous::getSourceCatalogId, sourceCatalogId)
                .list();
        List<Long> toRemoveCatalogIds = new ArrayList<>();
        for (CmsSynchronous synchronous : synchronousList) {
            if (validCatalogIds.contains(synchronous.getTargetCatalogId())) {
                if (synchronous.getEnabledFlag().equals(Status.DISABLE.getValue())) {
                    // 如果之前的被禁用了修改状态
                    // 只能有一条信息 更新同步状态（呈送还是拉取）
                    synchronous.setSynchronousType(synchronousType);
                    // 更新同步方式（实体 引用 链接）
                    synchronous.setSynchronousMode(synchronousMode);
                    // 更新状态为启用
                    synchronous.setEnabledFlag(Status.ENABLE.getValue());
                    synchronous.setUpdateBy(StpAdminUtil.getLoginUser().getUsername());
                    synchronous.setUpdateTime(LocalDateTime.now());
                    // 更新数据
                    this.updateById(synchronous);
                }
                // 启用中就不做修改并删除需要新增的目标ids
                toRemoveCatalogIds.add(synchronous.getTargetCatalogId());
            } else {
                // 不包含就说明没有当前信息就把当前信息设置为禁用状态
                synchronous.setEnabledFlag(Status.DISABLE.getValue());
                synchronous.setUpdateBy(StpAdminUtil.getLoginUser().getUsername());
                synchronous.setUpdateTime(LocalDateTime.now());
                // 更新数据
                this.updateById(synchronous);
            }
        }

        validCatalogIds.removeAll(toRemoveCatalogIds);
        if (validCatalogIds.isEmpty()) {
            // 如果没有需要新增的数据，则直接返回成功
            return Status.ENABLE.getValue();
        }

        // 批量新增同步信息
        List<CmsSynchronous> newSynchronousList = new ArrayList<>();
        for (Long catalogId : validCatalogIds) {
            //查询目标站点信息和栏目信息
            CmsCatalog targetCatalog = catalogService.getById(sourceCatalogId);
            CmsSite  targetSite= siteService.getSite(targetCatalog.getSiteId());
            cmsSynchronous.setTargetSiteId(targetSite.getSiteId());
            cmsSynchronous.setTargetSiteName(targetSite.getName());
            cmsSynchronous.setTargetCatalogName(targetCatalog.getName());
            cmsSynchronous.setEnabledFlag(Status.ENABLE.getValue());
            cmsSynchronous.setCreateBy(StpAdminUtil.getLoginUser().getUsername());
            cmsSynchronous.setUpdateBy(StpAdminUtil.getLoginUser().getUsername());
            cmsSynchronous.setCreateTime(LocalDateTime.now());
            cmsSynchronous.setUpdateTime(LocalDateTime.now());
            CmsSynchronous newSynchronous = new CmsSynchronous();
            BeanUtils.copyProperties(cmsSynchronous, newSynchronous);
            newSynchronous.setTargetCatalogId(catalogId);
            newSynchronousList.add(newSynchronous);
        }
        this.saveBatch(newSynchronousList);

        return Status.ENABLE.getValue();
    }

    /**
     * 查询栏目同步关系
     * 
     * @param id 栏目同步关系主键
     * @return 栏目同步关系
     */
    @Override
    public CmsSynchronous selectCmsSynchronousById(Long id)
    {
        return cmsSynchronousMapper.selectCmsSynchronousById(id);
    }

    /**
     * 查询栏目同步关系列表
     * 
     * @param cmsSynchronous 栏目同步关系
     * @return 栏目同步关系
     */
    @Override
    public List<CmsSynchronous> selectCmsSynchronousList(CmsSynchronous cmsSynchronous)
    {
        return cmsSynchronousMapper.selectCmsSynchronousList(cmsSynchronous);
    }

    /**
     * 新增栏目同步关系
     *
     * @param cmsSynchronous 栏目同步关系
     * @param userName
     * @return 结果
     */
    @Override
    public int insertCmsSynchronous(CmsSynchronous cmsSynchronous, String userName)
    {

        //查询目标站点信息和栏目信息
        CmsCatalog targetCatalog = catalogMapper.selectById(cmsSynchronous.getTargetCatalogId());
        CmsSite  targetSite= siteService.getSite(targetCatalog.getSiteId());

        cmsSynchronous.setTargetSiteId(targetSite.getSiteId());
        cmsSynchronous.setTargetSiteName(targetSite.getName());
        cmsSynchronous.setTargetCatalogName(targetCatalog.getName());
        cmsSynchronous.setEnabledFlag("0");
        cmsSynchronous.setCreateBy(userName);
        cmsSynchronous.setUpdateBy(userName);
        cmsSynchronous.setCreateTime(LocalDateTime.now());
        cmsSynchronous.setUpdateTime(LocalDateTime.now());
        return cmsSynchronousMapper.insertCmsSynchronous(cmsSynchronous);
    }

    /**
     * 修改栏目同步关系
     * 
     * @param cmsSynchronous 栏目同步关系
     * @return 结果
     */
    @Override
    public int updateCmsSynchronous(CmsSynchronous cmsSynchronous)
    {
        cmsSynchronous.setUpdateTime(LocalDateTime.now());
        return cmsSynchronousMapper.updateCmsSynchronous(cmsSynchronous);
    }

    /**
     * 批量删除栏目同步关系
     * 
     * @param ids 需要删除的栏目同步关系主键
     * @return 结果
     */
    @Override
    public int deleteCmsSynchronousByIds(Long[] ids)
    {
        //修改数据状态为禁用

        return cmsSynchronousMapper.deleteCmsSynchronousByIds(ids);
    }

    /**
     * 删除栏目同步关系信息
     * 
     * @param id 栏目同步关系主键
     * @return 结果
     */
    @Override
    public int deleteCmsSynchronousById(Long id)
    {
        return cmsSynchronousMapper.deleteCmsSynchronousById(id);
    }
}
