package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.R;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsCopyAuth;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.CmsSynchronous;
import com.chestnut.contentcore.domain.dto.CatalogUpdateDTO;
import com.chestnut.contentcore.enums.*;
import com.chestnut.contentcore.mapper.CmsCatalogMapper;
import com.chestnut.contentcore.mapper.CmsSynchronousMapper;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsCopyAuthService;
import com.chestnut.contentcore.service.ICmsSynchronousService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.system.security.StpAdminUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 栏目同步关系Service业务层处理
 *
 * @author chestnut
 * @date 2023-11-17
 */
@Service
@RequiredArgsConstructor
public class CmsSynchronousServiceImpl extends ServiceImpl<CmsSynchronousMapper, CmsSynchronous> implements ICmsSynchronousService {
    private final CmsSynchronousMapper cmsSynchronousMapper;

    private final ISiteService siteService;
    private final ICmsCopyAuthService cmsCopyAuthService;
    private final ICatalogService catalogService;

    private final CmsCatalogMapper catalogMapper;

    @Override
    public List<Long> selectCmsSynchronousByCatalogId(Long sourceCatalogId, String synchronousType, String synchronousMode) {

        // 查询当前栏目的当前操作（类型和状态）
        List<CmsSynchronous> synchronousList = this.lambdaQuery()
                .eq(CmsSynchronous::getSourceCatalogId, sourceCatalogId)
                .eq(CmsSynchronous::getSynchronousType, synchronousType)
                .eq(CmsSynchronous::getSynchronousMode, synchronousMode)
                .eq(CmsSynchronous::getEnabledFlag, Status.ENABLE.getValue())
                .list();
        List<Long> list = synchronousList.stream().map(s -> s.getTargetCatalogId()).toList();
        return list;
    }

    /**
     * 把查询出来的同步关系置为禁用
     *
     * @param sourceCatalogId 当前栏目
     * @param synchronousType 同步类型（1=实体 3=引用 4=链接）
     * @param synchronousMode 同步方式（0=呈送 1=链接）
     */
    private void disablePreviousSynchronousInfo(Long sourceCatalogId, String synchronousType, String synchronousMode) {
        List<CmsSynchronous> synchronousList = getSynchronousList(sourceCatalogId, synchronousType, synchronousMode);
        if (!synchronousList.isEmpty()) {
            for (CmsSynchronous synchronous : synchronousList) {
                synchronous.setEnabledFlag(Status.DISABLE.getValue());
                synchronous.setUpdateBy(StpAdminUtil.getLoginUser().getUsername());
                synchronous.setUpdateTime(LocalDateTime.now());
                this.updateById(synchronous);
            }
        }

    }

    /**
     * 查询当前站点的具体某一种权限
     *
     * @param sourceCatalogId 当前栏目
     * @param synchronousType 同步类型（1=实体 3=引用 4=链接）
     * @param synchronousMode 同步方式（0=呈送 1=链接）
     * @return
     */
    private List<CmsSynchronous> getSynchronousList(Long sourceCatalogId, String synchronousType, String synchronousMode) {
        return this.lambdaQuery()
                .eq(CmsSynchronous::getSourceCatalogId, sourceCatalogId)
                .eq(CmsSynchronous::getSynchronousType, synchronousType)
                .eq(CmsSynchronous::getSynchronousMode, synchronousMode)
                .list();
    }
    /**
     * 重置同步关系

     * @return
     */
    @Override
    public String addSynchronizationAttribute(CatalogUpdateDTO dto) {

        //呈送实体
        List<Long> submitEntity = dto.getSubmitEntity();
        String message = addSynchronizationAttribute1(submitEntity, dto.getCatalogId(), String.valueOf(ContentCopyType.Independency), SynchronousModeType.FORWARD_OR_SEND.getValue());
        if(!message.equals(Status.ENABLE.getValue())){
            return message;
        }
        //呈送引用
        List<Long> submitReferences = dto.getSubmitReferences();
        String message1 = addSynchronizationAttribute1(submitReferences, dto.getCatalogId(), String.valueOf(ContentCopyType.Quote), SynchronousModeType.FORWARD_OR_SEND.getValue());
        if(!message1.equals(Status.ENABLE.getValue())){
            return message1;
        }
        //呈送链接
        List<Long> submissionLink = dto.getSubmissionLink();
        String message2 = addSynchronizationAttribute1(submissionLink, dto.getCatalogId(), String.valueOf(ContentCopyType.Linkd), SynchronousModeType.FORWARD_OR_SEND.getValue());
        if(!message2.equals(Status.ENABLE.getValue())){
            return message2;
        }
        //获取引用
        List<Long> getReferences = dto.getGetReferences();
        String message3 = addSynchronizationAttribute1(getReferences, dto.getCatalogId(), String.valueOf(ContentCopyType.Quote), SynchronousModeType.OBTAIN.getValue());
        if(!message3.equals(Status.ENABLE.getValue())){
            return message3;
        }
        //获取链接
        List<Long> getLink = dto.getGetLink();
        String message4 = addSynchronizationAttribute1(getLink, dto.getCatalogId(), String.valueOf(ContentCopyType.Linkd), SynchronousModeType.OBTAIN.getValue());
        if(!message4.equals(Status.ENABLE.getValue())){
            return message4;
        }
        return Status.ENABLE.getValue();
    }
    /**
     * 重置同步关系
     *
     * @param catalogIds      目标站点
     * @param sourceCatalogId 当前站点
     * @param synchronousType 同步类型（1=实体 3=引用 4=链接）
     * @param synchronousMode 同步方式（0=呈送 1=链接）
     * @return
     */
    public String addSynchronizationAttribute1(List<Long> catalogIds, Long sourceCatalogId, String synchronousType, String synchronousMode) {
        // 查询源站点信息和源栏目信息
        CmsCatalog sourceCatalog = catalogService.getById(sourceCatalogId);  // 查询源栏目信息
        CmsSite sourceSite = siteService.getSite(sourceCatalog.getSiteId());  // 查询源站点信息
        if (catalogIds.isEmpty()) {
            // 如果当前操作目标ids是空就把之前的信息都设置为禁用
            disablePreviousSynchronousInfo(sourceCatalogId, synchronousType, synchronousMode);
            return Status.ENABLE.getValue();
        }
        // 查询目标站点是否具有拉取或呈送的权限;
        //去除自己站点的栏目id权限校验
        List<CmsCatalog> list = catalogService.lambdaQuery().in(CmsCatalog::getCatalogId, catalogIds).list();
        //过滤出当前站点的栏目
        List<Long> list1 = list.stream().filter(c -> c.getSiteId().equals(sourceCatalog.getSiteId())).map(CmsCatalog::getCatalogId).toList();
        //过滤出非当前站点的栏目
        List<Long> list2 = list.stream().filter(c -> !(c.getSiteId().equals(sourceCatalog.getSiteId()))).map(CmsCatalog::getCatalogId).toList();
        // 过滤没有权限的目标栏目
        List<Long> validCatalogIds = new ArrayList<>();
        List<CmsCopyAuth> copyAuthList = new ArrayList<>();
        if (!list1.isEmpty()) {
            validCatalogIds.addAll(list1);
        }
        if (!list2.isEmpty()) {
            copyAuthList = cmsCopyAuthService.lambdaQuery()
                    .eq(CmsCopyAuth::getTargetSiteId, sourceSite.getSiteId())
                    .eq(CmsCopyAuth::getEnabledFlag, Status.ENABLE.getValue())
                    .eq(SynchronousModeType.FORWARD_OR_SEND.getValue().equals(synchronousMode),CmsCopyAuth::getShareAndAcceptType,ShareAndAcceptType.ACCEPT.getValue())
                    .eq(SynchronousModeType.OBTAIN.getValue().equals(synchronousMode),CmsCopyAuth::getShareAndAcceptType,ShareAndAcceptType.SHARE.getValue())
                    .in(CmsCopyAuth::getSourceCatalogId, list2)
                    .list();
            if (copyAuthList.isEmpty()) {
                String str = synchronousMode.equals(SynchronousModeType.FORWARD_OR_SEND.getValue()) ? "接收" : "共享";
                return "当前操作缺少" + str + "权限";
            }
        }

        if (!list2.isEmpty() && !copyAuthList.isEmpty()) {
            for (Long catalogId : list2) {
                boolean isValid = false;
                for (CmsCopyAuth copyAuth : copyAuthList) {
                    if (copyAuth.getSourceCatalogId().equals(catalogId)) {
                        if ((SynchronousModeType.FORWARD_OR_SEND.getValue().equals(synchronousMode) && ShareAndAcceptType.ACCEPT.getValue().equals(copyAuth.getShareAndAcceptType())) ||
                                (SynchronousModeType.OBTAIN.getValue().equals(synchronousMode) && ShareAndAcceptType.SHARE.getValue().equals(copyAuth.getShareAndAcceptType()))) {
                            isValid = true;
                            break;
                        } else {
                            //没有权限直接报出目标站点没有权限
                            CmsCatalog catalog = catalogService.getById(catalogId);
                            CmsSite site = siteService.getSite(catalog.getSiteId());
                            if(synchronousMode.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())){
                                return "当前操作缺少" + site.getName() + "站点接收权限";
                            }else {
                                return "当前操作缺少" + catalog.getName() + "栏目共享权限";
                            }
                        }
                    }
                }
                if (isValid) {
                    validCatalogIds.add(catalogId);
                }
            }
        }


        if (validCatalogIds.isEmpty()) {
            // 如果没有需要新增的数据，则直接返回成功
            return Status.ENABLE.getValue();
        }

        // 查询当前栏目的当前操作（类型和状态）
        List<CmsSynchronous> synchronousList = getSynchronousList(sourceCatalogId, synchronousType, synchronousMode);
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
        // 构造同步信息对象
        CmsSynchronous cmsSynchronous = new CmsSynchronous(sourceSite.getSiteId(), sourceSite.getName(), sourceCatalogId, sourceCatalog.getName(), synchronousType, synchronousMode);

        // 批量新增同步信息
        List<CmsSynchronous> newSynchronousList = new ArrayList<>();
        for (Long catalogId : validCatalogIds) {
            //查询目标站点信息和栏目信息
            CmsCatalog targetCatalog = catalogService.getById(catalogId);
            CmsSite targetSite = siteService.getSite(targetCatalog.getSiteId());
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
}
