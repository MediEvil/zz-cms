package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.exception.GlobalException;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.ApproveBindDTO;
import com.chestnut.contentcore.domain.dto.ApproveDTO;
import com.chestnut.contentcore.domain.vo.ApplicationVO;
import com.chestnut.contentcore.domain.vo.ApproveDetailVO;
import com.chestnut.contentcore.domain.vo.ApproveNodeVO;
import com.chestnut.contentcore.domain.vo.ApproveObjectVO;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.enums.ApproveUserType;
import com.chestnut.contentcore.mapper.CmsApproveMapper;
import com.chestnut.contentcore.mapper.CmsContentApproveMapper;
import com.chestnut.contentcore.service.IApproveNodeDetailService;
import com.chestnut.contentcore.service.IApproveNodeService;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.domain.SysUser;
import com.chestnut.system.fixed.dict.EnableOrDisable;
import com.chestnut.system.service.ISysRoleService;
import com.chestnut.system.service.ISysUserService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Service
@RequiredArgsConstructor
public class ApproveServiceImpl extends ServiceImpl<CmsApproveMapper, CmsApprove> implements IApproveService {

    @Resource
    private ICatalogService catalogService;

    @Resource
    private IApproveNodeService approveNodeService;

    @Resource
    private IApproveNodeDetailService approveNodeDetailService;

    @Resource
    private CmsContentApproveMapper cmsContentApproveMapper;

    @Resource
    private ISysUserService userService;

    @Resource
    private ISysRoleService roleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addApprove(ApproveDTO dto) {
        //新增流程
        CmsApprove cmsApprove = new CmsApprove();
        BeanUtils.copyProperties(dto,cmsApprove);
        cmsApprove.setId(IdUtils.getSnowflakeId());
        // 新建流程时默认是禁用，禁用的流程不能申请
        cmsApprove.setStatus(EnableOrDisable.DISABLE);
        cmsApprove.setCreateBy(dto.getOperator().getUsername());
        cmsApprove.setCreateTime(LocalDateTime.now());
        //新增步骤表中默认开始节点和结束节点
        CmsApproveNode beginNode = CmsApproveNode.beginNode(
                cmsApprove.getId(),
                dto.getOperator().getUsername()
        );
        beginNode.setCreateTime(beginNode.getUpdateTime());
        beginNode.setCreateBy(beginNode.getUpdateBy());
        CmsApproveNode endNode = CmsApproveNode.endNode(
                cmsApprove.getId(),
                dto.getOperator().getUsername()
        );
        endNode.setCreateTime(beginNode.getUpdateTime());
        endNode.setCreateBy(beginNode.getUpdateBy());
        List<CmsApproveNode> nodeList = new ArrayList<>();
        nodeList.add(beginNode);
        nodeList.add(endNode);
        approveNodeService.saveBatch(nodeList);
        return this.baseMapper.insert(cmsApprove);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int freeze(ApproveDTO dto) {
        CmsApprove byId = getById(dto.getId());
        byId.setStatus(dto.getStatus());
        byId.setUpdateBy(dto.getOperator().getUsername());
        byId.setUpdateTime(LocalDateTime.now());
        int result = this.baseMapper.updateById(byId);
        if (result > 0){
            return 1;
        }
        return 0;
    }

    @Override
    public int statusSwitch(ApproveDTO dto) {
        CmsApprove cmsApprove = getById(dto.getId());
        if (cmsApprove.getStatus().equals(EnableOrDisable.ENABLE)) {
            // 查询该流程是否在使用中
            LambdaQueryWrapper<CmsContentApprove> cmsContentApproveQuery = new LambdaQueryWrapper<>();
            cmsContentApproveQuery.eq(CmsContentApprove::getApproveId, dto.getId()).eq(CmsContentApprove::getProcessStatus, ApproveProcessStatus.PROCESSING.getValue());
            long count = cmsContentApproveMapper.selectCount(cmsContentApproveQuery);
            if (count > 0) {
                throw new GlobalException("当前流程正在进行，不可冻结");
            }
            cmsApprove.setStatus(EnableOrDisable.DISABLE);
        }
        else {
            cmsApprove.setStatus(EnableOrDisable.ENABLE);
        }
        cmsApprove.setUpdateBy(dto.getOperator().getUsername());
        cmsApprove.setUpdateTime(LocalDateTime.now());

        return this.baseMapper.updateById(cmsApprove);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeApprove(Long approveId) {
        //删除流程具体步骤
        LambdaQueryWrapper<CmsApproveNode> csq = new LambdaQueryWrapper<>();
        csq.eq(CmsApproveNode::getApproveId, approveId);
        List<CmsApproveNode> stepsList = approveNodeService.list(csq);
        List<Long> stepIdList = stepsList.stream().map(CmsApproveNode::getId).toList();
        approveNodeService.removeBatchByIds(stepIdList);
        //查询并删除相关站点或栏目数据
        LambdaQueryWrapper<CmsCatalog> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsCatalog::getApproveId, approveId);
        List<CmsCatalog> catalogList = catalogService.list(cq);
        if (!catalogList.isEmpty()){
            catalogList.forEach(cmsCatalog -> {
                cmsCatalog.setApproveId(null);
            });
            catalogService.updateBatchById(catalogList);
        }

        return removeById(approveId);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int editApprove(ApproveDTO dto) {
        //更新流程表
        CmsApprove cmsApprove = new CmsApprove();
        BeanUtils.copyProperties(dto,cmsApprove);
        cmsApprove.setUpdateTime(LocalDateTime.now());
        cmsApprove.setUpdateBy(dto.getOperator().getUsername());
        if (!updateById(cmsApprove)){
            return 0;
        }
        return 1;
    }

    @Override
    public CmsApprove getSiteApproveInfo(Long siteId) {
        return this.baseMapper.getSiteApprove(siteId);
    }

    @Override
    public CmsApprove getCatalogApproveInfo(Long catalogId) {
        return this.baseMapper.getCatalogApprove(catalogId);
    }

    @Override
    public ApproveDetailVO getCatalogOrSiteApproveDetail(Long id) {

        Long approveId;
        //判断传入的ID类型（栏目ID，站点Id）
        approveId = catalogService.getById(id).getApproveId();
        if (Objects.isNull(approveId)) {
            return null;
        }
        //查询流程基本信息
        CmsApprove byId = this.getById(approveId);
        ApproveDetailVO detail = new ApproveDetailVO();
        BeanUtils.copyProperties(byId, detail);
        //查询流程节点信息
        LambdaQueryWrapper<CmsApproveNode> ns = new LambdaQueryWrapper<>();
        ns.eq(CmsApproveNode::getApproveId, approveId);
        ns.orderByAsc(CmsApproveNode::getNodeLevel);
        List<CmsApproveNode> nodeList = approveNodeService.list(ns);
        List<ApproveNodeVO> nodeVOList = new ArrayList<>();
        nodeList.forEach(cmsApproveNode -> {
            ApproveNodeVO approveNodeVO = new ApproveNodeVO();
            BeanUtils.copyProperties(cmsApproveNode, approveNodeVO);
            //查询该节点对象信息
            LambdaQueryWrapper<CmsApproveNodeDetail> ds = new LambdaQueryWrapper<>();
            ds.eq(CmsApproveNodeDetail::getNodeId, cmsApproveNode.getId());
            ds.eq(CmsApproveNodeDetail::getCatalogId, id);
            List<CmsApproveNodeDetail> detailList = approveNodeDetailService.list(ds);
            if (!detailList.isEmpty()) {
                approveNodeVO.setEditFlag(detailList.get(0).getEditFlag());
                approveNodeVO.setSameDeptFlag(detailList.get(0).getSameDeptFlag());
                List<ApproveObjectVO> objectVOList = new ArrayList<>();
                detailList.forEach(cmsApproveNodeDetail -> {
                    ApproveObjectVO approveObjectVO = new ApproveObjectVO();
                    BeanUtils.copyProperties(cmsApproveNodeDetail, approveObjectVO);
                    if (cmsApproveNodeDetail.getObjectType().equals(ApproveUserType.USER.getValue())) {
                        SysUser user = userService.getById(cmsApproveNodeDetail.getObjectId());

                        approveObjectVO.setObjectName(user.getUserName());
                    }
                    else {
                        SysRole role = roleService.getById(cmsApproveNodeDetail.getObjectId());
                        approveObjectVO.setObjectName(role.getRoleName());
                    }
                    objectVOList.add(approveObjectVO);
                });
                approveNodeVO.setObjectList(objectVOList);
            }
            nodeVOList.add(approveNodeVO);
        });
        detail.setNodeList(nodeVOList);

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindApprove(ApproveBindDTO dto) {

        //更新栏目表中信息
        CmsCatalog catalog = catalogService.getById(dto.getId());
        catalog.setApproveId(dto.getApproveId());
        catalog.setUpdateTime(LocalDateTime.now());
        catalog.setUpdateBy(dto.getOperator().getUsername());

        //存在历史数据的话，删除替换
        LambdaQueryWrapper<CmsApproveNodeDetail> ds = new LambdaQueryWrapper<>();
        ds.eq(CmsApproveNodeDetail::getCatalogId, dto.getId());
        List<CmsApproveNodeDetail> list = approveNodeDetailService.list(ds);
        if (!list.isEmpty()) {
            approveNodeDetailService.removeBatchByIds(list);
        }
        //新增节点详情数据
        List<CmsApproveNodeDetail> detailList = new ArrayList<>();
        dto.getNodeObjectDTOList().forEach(approveNodeObjectDTO -> {
            CmsApproveNodeDetail cmsApproveNodeDetail = new CmsApproveNodeDetail();
            BeanUtils.copyProperties(approveNodeObjectDTO, cmsApproveNodeDetail);
            cmsApproveNodeDetail.setCatalogId(dto.getId());
            cmsApproveNodeDetail.setCreateBy(dto.getOperator().getUsername());
            cmsApproveNodeDetail.setCreateTime(LocalDateTime.now());
            detailList.add(cmsApproveNodeDetail);
        });

        return approveNodeDetailService.saveBatch(detailList);
    }

    @Override
    public List<ApplicationVO> getCatalogByApproveId(Long approveId) {
        return this.baseMapper.getCatalogByApproveId(approveId);
    }


}
