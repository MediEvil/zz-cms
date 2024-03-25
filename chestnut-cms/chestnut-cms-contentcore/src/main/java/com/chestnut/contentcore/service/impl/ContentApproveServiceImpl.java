package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.CmsSynchronous;
import com.chestnut.contentcore.domain.dto.BatchApproveDTO;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.CopyContentCatalogDTO;
import com.chestnut.contentcore.domain.dto.CopyContentDTO;
import com.chestnut.contentcore.domain.vo.ApproveTrackDetailVO;
import com.chestnut.contentcore.domain.vo.ApproveTrackVO;
import com.chestnut.contentcore.domain.vo.ContentInfoVO;
import com.chestnut.contentcore.enums.ApproveNodeOpe;
import com.chestnut.contentcore.enums.ApproveNodeType;
import com.chestnut.contentcore.enums.ApproveOpe;
import com.chestnut.contentcore.enums.ApproveProcessResult;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.enums.ApproveUserType;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.ContentDisplayTimeType;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.enums.SynchronousModeType;
import com.chestnut.contentcore.mapper.CmsContentApproveMapper;
import com.chestnut.contentcore.service.IApproveNodeDetailService;
import com.chestnut.contentcore.service.IApproveNodeService;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.ICatalogApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsSynchronousService;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.service.IPublishService;
import com.chestnut.system.domain.SysUser;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.service.ISysRoleService;
import com.chestnut.system.service.ISysUserService;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentApproveServiceImpl extends ServiceImpl<CmsContentApproveMapper, CmsContentApprove> implements IContentApproveService {
    @Resource
    private ICmsSynchronousService cmsSynchronousService;
    private final ICatalogService catalogService;
    private final ICatalogApproveService catalogApproveService;
    private final ISysRoleService roleService;
    @Resource
    private IContentService contentService;

    @Resource
    private IPublishService publishService;

    @Resource
    private IApproveService approveService;

    @Resource
    private IApproveNodeService approveNodeService;

    @Resource
    private IContentApproveHistoryService contentApproveHistoryService;

    @Resource
    private IApproveNodeDetailService approveNodeDetailService;

    @Resource
    private ISysUserService userService;

    @Override
    public CmsContentApprove addContentApprove(Long contentId, Long approveId, String createBy) {
        CmsContentApprove cmsContentApprove = new CmsContentApprove();
        cmsContentApprove.setApproveId(approveId);
        cmsContentApprove.setContentId(contentId);
        cmsContentApprove.setProcessStatus(ApproveProcessStatus.PROCESSING.getValue());
        cmsContentApprove.createBy(createBy);
        cmsContentApprove.setVersion(1);
        save(cmsContentApprove);
        return cmsContentApprove;
    }

    @Override
    public void applyReturn(List<ContentApproveDTO> dtos, LoginUser user) {

        List<CmsContentApprove> cmsContentApproves = new ArrayList<>();

        dtos.forEach(dto -> {
            CmsContentApprove byId = this.getById(dto.getContentApproveId());
            byId.setProcessStatus(ApproveProcessStatus.RETURNAPPLICATION.getValue());
            byId.setRemark(dto.getRemark());
            byId.updateBy(user.getUsername());

            cmsContentApproves.add(byId);
        });

        updateBatchById(cmsContentApproves);
    }

    @Override
    public ApproveTrackVO getApproveTrack(Long contentApproveId) {
        //获取基本信息
        ApproveTrackVO contentApproveInfo = this.baseMapper.getContentApproveInfo(contentApproveId);
        List<ApproveTrackDetailVO> approveTrack = this.baseMapper.getApproveTrack(contentApproveId);
        approveTrack.forEach(approveTrackDetailVO -> {

            if (Objects.nonNull(approveTrackDetailVO.getApproveOperate()) && approveTrackDetailVO.getApproveOperate().equals(ApproveNodeOpe.WAITPROCESS.getValue())) {
                StringBuilder sb = new StringBuilder();
                if (approveTrackDetailVO.getApproveLevel() == 0) {
                    LambdaQueryWrapper<SysUser> su = new LambdaQueryWrapper<>();
                    su.eq(SysUser::getUserName, contentApproveInfo.getApplyBy());
                    SysUser one = userService.getOne(su);
                    sb.append(one.getUserName() + ",");
                }
                else {
                    List<SysUser> nodeUser = this.getNodeUser(contentApproveId, approveTrackDetailVO.getApproveLevel());
                    if (!nodeUser.isEmpty()) {
                        nodeUser.forEach(sysUser -> {
                            sb.append(sysUser.getUserName() + ",");
                        });
                    }

                }
                approveTrackDetailVO.setToProcessBy(sb.toString());
            }
        });
        //查看当前流程是否处于结束节点，判断是否返回下一节点名称
        if (contentApproveInfo.getProcessStatus().equals(ApproveProcessStatus.FINISH.getValue())) {
            //查询当前流程结束节点的创建时间作为结束时间
            LambdaQueryWrapper<CmsApproveNode> cs = new LambdaQueryWrapper<>();
            cs.eq(CmsApproveNode::getApproveId, contentApproveInfo.getApproveId());
            cs.eq(CmsApproveNode::getNodeType, ApproveNodeType.END.getValue());
            CmsApproveNode endNode = approveNodeService.getOne(cs);
            LambdaQueryWrapper<CmsContentApproveHistory> cc = new LambdaQueryWrapper<>();
            cc.eq(CmsContentApproveHistory::getContentApproveId, contentApproveId)
                    .eq(CmsContentApproveHistory::getApproveLevel, endNode.getNodeLevel());
            CmsContentApproveHistory endHistory = contentApproveHistoryService.getOne(cc);
            contentApproveInfo.setFinishTime(endHistory.getCreateTime());
            //计算相差的天数
            long days = Duration.between(contentApproveInfo.getApplyTime(), contentApproveInfo.getFinishTime()).toDays();
            contentApproveInfo.setProcessDay(days);
            long hours = Duration.between(contentApproveInfo.getApplyTime(), contentApproveInfo.getFinishTime()).toHours();
            contentApproveInfo.setProcessHour(hours);
        }
        else {
            CmsContentApprove byId = getById(contentApproveId);
            CmsContentApproveHistory approveHistory = contentApproveHistoryService.getById(byId.getLastHistoryId());
            LambdaQueryWrapper<CmsApproveNode> ca = new LambdaQueryWrapper<>();
            ca.eq(CmsApproveNode::getApproveId, byId.getApproveId())
                    .eq(CmsApproveNode::getNodeLevel, approveHistory.getApproveLevel() + 1);
            CmsApproveNode nextNode = approveNodeService.getOne(ca);
            ApproveTrackDetailVO approveTrackDetailVO = new ApproveTrackDetailVO();
            approveTrackDetailVO.setNodeName(nextNode.getNodeName());
            approveTrackDetailVO.setApproveLevel(nextNode.getNodeLevel());
            approveTrack.add(approveTrackDetailVO);
        }
        contentApproveInfo.setDetailVOList(approveTrack);

        return contentApproveInfo;
    }

    @Override
    public ContentInfoVO getContentApproveInfo(Long contentApproveId) {
        ContentInfoVO contentInfoVO = new ContentInfoVO();
        CmsContentApprove byId = this.getById(contentApproveId);
        CmsContentApproveHistory history = contentApproveHistoryService.getById(byId.getLastHistoryId());
        //获取当前流程的基本信息
        contentInfoVO.setCatalogId(contentService.getById(byId.getContentId()).getCatalogId());
        contentInfoVO.setContentApproveId(contentApproveId);
        contentInfoVO.setProcessStatus(byId.getProcessStatus());
        contentInfoVO.setApproveLevel(history.getApproveLevel());
        if (byId.getProcessStatus().equals(ApproveProcessStatus.RETURNAPPLICATION.getValue())) {
            contentInfoVO.setRemark(byId.getRemark());
        }
        LambdaQueryWrapper<CmsApproveNode> cs = new LambdaQueryWrapper<>();
        cs.eq(CmsApproveNode::getApproveId, byId.getApproveId());
        List<CmsApproveNode> nodeList = approveNodeService.list(cs);
        List<CmsApproveNode> canReturnNodeList = new ArrayList<>();
        nodeList.forEach(cmsApproveNode -> {
            //获取该节点可进行的操作
            if (cmsApproveNode.getNodeLevel().equals(history.getApproveLevel())) {
                contentInfoVO.setPassOpe(cmsApproveNode.getPassOpe());
                contentInfoVO.setTerminateOpe(cmsApproveNode.getTerminateOpe());
                contentInfoVO.setSendBackOpe(cmsApproveNode.getSendBackOpe());
            }
            if (cmsApproveNode.getNodeLevel() < history.getApproveLevel()) {
                canReturnNodeList.add(cmsApproveNode);
            }
        });
        contentInfoVO.setCanReturnNodeList(canReturnNodeList);
        //查询当前节点，是否允许修改
        List<CmsApproveNode> collect = nodeList.stream().filter(cmsApproveNode -> cmsApproveNode.getNodeLevel().equals(history.getApproveLevel())).toList();
        CmsApproveNode cmsApproveNode = collect.get(0);
        if (cmsApproveNode.getNodeType().equals(ApproveNodeType.APPROVE.getValue())) {
            LambdaQueryWrapper<CmsApproveNodeDetail> cc = new LambdaQueryWrapper<>();
            cc.eq(CmsApproveNodeDetail::getNodeId, cmsApproveNode.getId())
                    .eq(CmsApproveNodeDetail::getCatalogId, contentInfoVO.getCatalogId())
                    .last("limit 1");
            CmsApproveNodeDetail one = approveNodeDetailService.getOne(cc);
            contentInfoVO.setEditFlag(one.getEditFlag());
        }
        else {
            contentInfoVO.setEditFlag(YesOrNo.NO);
        }

        //判断是否是终审
        if (history.getApproveLevel() == nodeList.size() - 2) {
            contentInfoVO.setFinalApproveFlag(YesOrNo.YES);
        }
        else {
            contentInfoVO.setFinalApproveFlag(YesOrNo.NO);
            //得到下一节点节点可操作人的详细信息
            List<SysUser> nodeUser = this.getNodeUser(contentApproveId, history.getApproveLevel() + 1);
            contentInfoVO.setNextNodeUser(nodeUser);
        }
        return contentInfoVO;
    }

    @Override
    public ContentInfoVO getUserAndRoleByNode(Long approveId, Integer approveLevel, Long catalogId) {
        ContentInfoVO contentInfoVO = new ContentInfoVO();
        List<CmsApproveNodeDetail> cmsApproveNodeDetailList = approveNodeDetailService.getCmsApproveDetail(approveId, approveLevel, catalogId);
        List<Long> userIds = new ArrayList<>();
        List<Long> roleIds = new ArrayList<>();
        cmsApproveNodeDetailList.forEach(cmsApproveNodeDetail -> {
            if (cmsApproveNodeDetail.getObjectType().equals(ApproveUserType.USER.getValue())) {
                userIds.add(cmsApproveNodeDetail.getObjectId());
            }
            else {
                roleIds.add(cmsApproveNodeDetail.getObjectId());
            }
        });
        if (!userIds.isEmpty()) {
            contentInfoVO.setUserList(userService.listByIds(userIds));
        }
        if (!roleIds.isEmpty()) {
            contentInfoVO.setRoleList(roleService.listByIds(roleIds));
        }
        return contentInfoVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doApprove(ContentApproveDTO dto) throws TemplateException, IOException {
//        CmsContentApprove contentApprove = getById(dto.getContentApproveId());
//        //获取内容绑定的流程信息
//        CmsApprove approve = approveService.getById(contentApprove.getApproveId());
//        Integer approveLevel = dto.getApproveLevel();
//        Integer ope = dto.getOpe();
//        //判断是否为最终审
//        if (approveLevel == approve.getApproveLevel()){
//            //更新内容审批流程表
//            this.baseMapper.updateContentApprove(contentApprove.getId(), approveLevel,ope, contentApprove.getVersion(), dto.getOperator().getUserId(),dto.getRemark(), LocalDateTime.now());
//            //更新内容表
//            CmsContent content = contentService.getById(contentApprove.getContentId());
//            if (ope == ApproveOpe.PASS.getValue()){
//                //更新内容审核状态
//                content.setApproveStatus(ContentApproveStatus.PASS.getValue());
//                content.setUpdateBy(dto.getOperator().getUsername());
//                content.setUpdateTime(LocalDateTime.now());
//                content.setApproveTime(LocalDateTime.now());
//                content.setApproveBy(dto.getOperator().getUsername());
//                //判断内容显示时间类型，更新内容显示时间
//                if (content.getDisplayTimeType().equals(ContentDisplayTimeType.APPROVETIME.getValue())){
//                    content.setDisplayTime(LocalDateTime.now());
//                }
//                List<Long> contentIdList = new ArrayList<>();
//                contentIdList.add(contentApprove.getContentId());
//                //发布内容
//                publishService.publishContent(contentIdList, dto.getOperator());
//            }else {
//                //更新内容审核状态
//                content.setApproveStatus(ContentApproveStatus.REJECT.getValue());
//                content.setUpdateBy(dto.getOperator().getUsername());
//                content.setUpdateTime(LocalDateTime.now());
//                content.setApproveTime(LocalDateTime.now());
//                content.setApproveBy(dto.getOperator().getUsername());
//            }
//            contentService.updateById(content);
//
//
//        }else {if (ope == ApproveOpe.PASS.getValue()){
//            this.baseMapper.updateContentApprove(contentApprove.getId(),approveLevel,0,contentApprove.getVersion(),dto.getOperator().getUserId(), dto.getRemark(), LocalDateTime.now());
//        }else {
//            this.baseMapper.updateContentApprove(contentApprove.getId(),approveLevel,2,contentApprove.getVersion(),dto.getOperator().getUserId(), dto.getRemark(), LocalDateTime.now());
//            //修改内容表状态字段
//            CmsContent content = contentService.getById(contentApprove.getContentId());
//            content.setApproveStatus(ContentApproveStatus.REJECT.getValue());
//            content.setApproveTime(LocalDateTime.now());
//            content.setUpdateBy(dto.getOperator().getUsername());
//            content.setUpdateTime(LocalDateTime.now());
//            content.setApproveBy(dto.getOperator().getUsername());
//            contentService.updateById(content);
//        }
//        }
//        //新增内容审批历史记录
//        CmsContentApproveHistory history = new CmsContentApproveHistory();
//        history.setContentId(contentApprove.getContentId());
//        history.setContentApproveId(contentApprove.getId());
//        history.setUserId(dto.getOperator().getUserId());
//        history.setApproveOperate(ope);
//        history.setApproveLevel(approveLevel);
//        history.setCreateBy(dto.getOperator().getUsername());
//        history.setCreateTime(LocalDateTime.now());
//        if (ope == 2){
//            history.setRemark(dto.getRemark());
//        }
//        contentApproveHistoryService.save(history);
//        //查看当前文章是否为已发布如果发布了就会走同步属性
//        CmsContent content = contentService.getById(contentApprove.getContentId());
//        if (content != null && content.getStatus().equals(ContentStatus.PUBLISHED)) {
//            Long catalogId = content.getCatalogId();
//            CmsCatalogApprove catalogApprove = catalogApproveService.getOne(new QueryWrapper<CmsCatalogApprove>().eq("catalog_id", catalogId));
//            if (catalogApprove != null) {
//                CmsCatalog catalog = this.catalogService.getById(catalogId);
//                if (CatalogSyncType.DURING_REVIEW.getValue().equals(catalog.getSyncType())) {
//                    ArrayList<Long> contIds = new ArrayList<>();
//                    contIds.add(content.getContentId());
//                    LoginUser loginUser = StpAdminUtil.getLoginUser();
//                    handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(), contIds, loginUser); // 呈送
//                    handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds, loginUser); // 接收
//                }
//            }
//        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchApprove(BatchApproveDTO dto) {
        dto.getContentApproveIds().forEach(contentApproveId -> {
            CmsContentApprove contentApprove = this.getById(contentApproveId);
            //查询当前流程的进度
            CmsContentApproveHistory processingHistory = contentApproveHistoryService.getById(contentApprove.getLastHistoryId());
            Integer approveLevel = processingHistory.getApproveLevel();
            //查询当前流程的节点数量
            LambdaQueryWrapper<CmsApproveNode> cs = new LambdaQueryWrapper<>();
            cs.eq(CmsApproveNode::getApproveId, contentApprove.getApproveId());
            int nodeNum = approveNodeService.list(cs).size();
            if (dto.getApproveOperate().equals(ApproveNodeOpe.PASS.getValue())) {
                processingHistory.setUserId(dto.getOperator().getUserId());
                processingHistory.updateBy(dto.getOperator().getUsername());
                processingHistory.setApproveOperate(ApproveNodeOpe.PASS.getValue());
                processingHistory.setRemark("批量通过");
                contentApproveHistoryService.updateById(processingHistory);
                //判官是否是终审
                if (approveLevel == nodeNum - 2) {
                    //更改history表数据
                    this.finalApprovePass(contentApprove, processingHistory.getApproveLevel(), dto.getOperator());
                }
                else {
                    this.middleApprovePass(contentApprove, new ArrayList<>(), processingHistory.getApproveLevel(), dto.getOperator());
                }
            }
            else {
                processingHistory.setUserId(dto.getOperator().getUserId());
                processingHistory.updateBy(dto.getOperator().getUsername());
                processingHistory.setApproveOperate(ApproveNodeOpe.TERMINATE.getValue());
                processingHistory.setRemark("批量终止");
                contentApproveHistoryService.updateById(processingHistory);
                this.terminateApprove(contentApprove, ApproveOpe.REJECT.getValue(), dto.getOperator(), processingHistory.getRemark());
            }
        });
    }

    @Override
    public List<SysUser> getNodeUser(Long contentApproveId, Integer nodeLevel) {
        CmsContentApprove contentApprove = getById(contentApproveId);
        CmsContent content = contentService.getById(contentApprove.getContentId());
        Set<Long> canApproveUserIds = contentApproveHistoryService.getCanApproveUserIds(contentApprove.getApproveId(), nodeLevel, content.getCatalogId());
        List<Long> idList = new ArrayList<>(canApproveUserIds);
        if (idList.isEmpty()) {
            return new ArrayList<>();
        }
        return userService.listByIds(idList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doApproveNew(ContentApproveDTO dto) {

        CmsContentApprove contentApprove = getById(dto.getContentApproveId());
        CmsContentApproveHistory approveHistory = contentApproveHistoryService.getById(contentApprove.getLastHistoryId());
        CmsContent content = contentService.getById(contentApprove.getContentId());
        approveHistory.setApproveOperate(dto.getApproveOperate());
        approveHistory.setUserId(dto.getOperator().getUserId());
        approveHistory.updateBy(dto.getOperator().getUsername());
        if (dto.getApproveOperate().equals(ApproveNodeOpe.PASS.getValue())) {
            if (Objects.nonNull(dto.getRemark())) {
                approveHistory.setRemark(dto.getRemark());
            }
            else {
                approveHistory.setRemark("审核通过此申请");
            }
            contentApproveHistoryService.updateById(approveHistory);
            //判断是否为终审
            if (dto.getFinalApproveFlag().equals(YesOrNo.YES)) {
                this.finalApprovePass(contentApprove, dto.getApproveLevel(), dto.getOperator());
            }
            else {
                this.middleApprovePass(contentApprove, dto.getUserIds(), dto.getApproveLevel(), dto.getOperator());
            }
        }
        else if (dto.getApproveOperate().equals(ApproveNodeOpe.TERMINATE.getValue())) {
            if (Objects.nonNull(dto.getRemark())) {
                approveHistory.setRemark(dto.getRemark());
            }
            else {
                approveHistory.setRemark("将此申请终止");
            }
            contentApproveHistoryService.updateById(approveHistory);
            this.terminateApprove(contentApprove, dto.getTerminateOperate(), dto.getOperator(), approveHistory.getRemark());
        }
        else {
            Set<Long> canApproveUser = new HashSet<>();
            //退回操作
            if (Objects.nonNull(dto.getRemark())) {
                approveHistory.setRemark(dto.getRemark());
            }
            else {
                approveHistory.setRemark("将此申请进行退回");
            }
            contentApproveHistoryService.updateById(approveHistory);
            //判断是否退回到开始节点
            if (dto.getReturnTo() == 0) {
                LambdaQueryWrapper<SysUser> ss = new LambdaQueryWrapper<>();
                ss.eq(SysUser::getUserName, contentApprove.getCreateBy());
                SysUser createBy = userService.getOne(ss);
                canApproveUser.add(createBy.getUserId());
                //新建开始节点history信息
                CmsContentApproveHistory newBeginHistory = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), contentApprove.getContentId(), contentApprove.getId(), canApproveUser.toString(), null, 0, ApproveNodeOpe.WAITPROCESS.getValue(), null);
                newBeginHistory.setCreateBy(dto.getOperator().getUsername());
                newBeginHistory.setCreateTime(LocalDateTime.now());
                contentApproveHistoryService.save(newBeginHistory);
                //更新contentapprove
                contentApprove.setLastHistoryId(newBeginHistory.getId());
                contentApprove.setProcessStatus(ApproveProcessStatus.RETURNED.getValue());
                contentApprove.updateBy(dto.getOperator().getUsername());
                this.updateById(contentApprove);
            }
            else {
                //判断userList，roleList是否为空，如果为空，则默认退回至该一节点操作人
                //查询退回节点的操作人
                if (dto.getUserIds().isEmpty()) {
                    LambdaQueryWrapper<CmsContentApproveHistory> cs = new LambdaQueryWrapper<>();
                    cs.eq(CmsContentApproveHistory::getContentApproveId, contentApprove.getId())
                            .eq(CmsContentApproveHistory::getApproveLevel, dto.getReturnTo());
                    cs.orderByDesc(CmsContentApproveHistory::getCreateTime).last("limit 1");
                    CmsContentApproveHistory oldHistory = contentApproveHistoryService.getOne(cs);
                    Set<Long> canApproveUserIds = new HashSet<>();
                    canApproveUserIds.add(oldHistory.getUserId());
                    CmsContentApproveHistory nextNode = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), content.getContentId(), contentApprove.getId(), canApproveUserIds.toString(), null, oldHistory.getApproveLevel(), ApproveNodeOpe.WAITPROCESS.getValue(), null);
                    nextNode.setCreateTime(LocalDateTime.now());
                    nextNode.setCreateBy(dto.getOperator().getUsername());
                    contentApproveHistoryService.save(nextNode);
                    contentApprove.setLastHistoryId(nextNode.getId());

                }
                else {
                    Set<Long> canApproveUserIds = new HashSet<>(dto.getUserIds());
                    CmsContentApproveHistory returnNode = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), content.getContentId(), contentApprove.getId(), canApproveUserIds.toString(), null, dto.getReturnTo(), ApproveNodeOpe.WAITPROCESS.getValue(), null);
                    returnNode.setCreateTime(LocalDateTime.now());
                    returnNode.setCreateBy(dto.getOperator().getUsername());
                    contentApproveHistoryService.save(returnNode);
                    contentApprove.setLastHistoryId(returnNode.getId());
                }
                contentApprove.setProcessStatus(ApproveProcessStatus.RETURNED.getValue());
                contentApprove.updateBy(dto.getOperator().getUsername());
                this.updateById(contentApprove);
            }
        }
    }


    /**
     * 终审审批通过
     *
     * @param contentApprove
     * @param approveLevel
     * @param user
     */
    public void finalApprovePass(CmsContentApprove contentApprove, Integer approveLevel, LoginUser user) {
        CmsContentApproveHistory endNodeHistory = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), contentApprove.getContentId(), contentApprove.getId(), null, null, approveLevel + 1, null, null);
        endNodeHistory.createBy(user.getUsername());
        contentApproveHistoryService.save(endNodeHistory);
        //更改contentApprove表数据
        contentApprove.setProcessStatus(ApproveProcessStatus.FINISH.getValue());
        contentApprove.setProcessResult(ApproveProcessResult.AGREE.getValue());
        contentApprove.updateBy(user.getUsername());
        contentApprove.setLastHistoryId(endNodeHistory.getId());
        this.updateById(contentApprove);
        //修改content表数据并发布信息
        CmsContent content = contentService.getById(contentApprove.getContentId());
        content.setApproveStatus(ContentApproveStatus.PASS.getValue());
        content.setApproveBy(user.getUsername());
        content.setApproveTime(LocalDateTime.now());
        content.updateBy(user.getUsername());
        //判断内容显示时间类型，更新内容显示时间
        if (content.getDisplayTimeType().equals(ContentDisplayTimeType.APPROVETIME.getValue())) {
            content.setDisplayTime(LocalDateTime.now());
        }
        contentService.updateById(content);
        List<Long> contentIdList = new ArrayList<>();
        contentIdList.add(contentApprove.getContentId());
        try {
            publishService.publishContent(contentIdList, user);
        } catch (Exception e) {
            log.error("信息发布失败", e);
        }
        //同步审核通过的信息
        contentService.synchronousApproved(content.getContentId(), content.getCatalogId(), user);
    }

    /**
     * 非终审审批通过
     *
     * @param contentApprove
     * @param approveLevel
     * @param user
     */
    public void middleApprovePass(CmsContentApprove contentApprove, List<Long> userList, Integer approveLevel, LoginUser user) {
        CmsContent content = contentService.getById(contentApprove.getContentId());
        Set<Long> canApproveUserIds = new HashSet<>();
        if (userList.isEmpty()) {
            canApproveUserIds.addAll(contentApproveHistoryService.getCanApproveUserIds(contentApprove.getApproveId(), approveLevel + 1, content.getCatalogId()));
        }
        else {
            canApproveUserIds.addAll(userList);
        }
        CmsContentApproveHistory nextNode = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), content.getContentId(), contentApprove.getId(), canApproveUserIds.toString(), null, approveLevel + 1, ApproveNodeOpe.WAITPROCESS.getValue(), null);
        nextNode.createBy(user.getUsername());
        contentApproveHistoryService.save(nextNode);
        if (contentApprove.getProcessStatus().equals(ApproveProcessStatus.RETURNED.getValue())) {
            contentApprove.setProcessStatus(ApproveProcessStatus.PROCESSING.getValue());
        }
        contentApprove.updateBy(user.getUsername());
        contentApprove.setLastHistoryId(nextNode.getId());
        this.updateById(contentApprove);
    }

    public void terminateApprove(CmsContentApprove contentApprove, Integer terminateOpe, LoginUser user, String remark) {
        CmsContent content = contentService.getById(contentApprove.getContentId());
        //查询当前流程的节点数量
        LambdaQueryWrapper<CmsApproveNode> cs = new LambdaQueryWrapper<>();
        cs.eq(CmsApproveNode::getApproveId, contentApprove.getApproveId());
        int nodeNum = approveNodeService.list(cs).size();
        //新建结束节点history数据
        CmsContentApproveHistory endNodeHistory = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), contentApprove.getContentId(), contentApprove.getId(), null, null, nodeNum - 1, null, null);
        endNodeHistory.createBy(user.getUsername());
        contentApproveHistoryService.save(endNodeHistory);
        //更改contentApprove表数据
        contentApprove.setProcessStatus(ApproveProcessStatus.FINISH.getValue());
        contentApprove.updateBy(user.getUsername());
        contentApprove.setLastHistoryId(endNodeHistory.getId());
        //修改content表数据并发布信息
        if (terminateOpe.equals(ApproveOpe.REJECT.getValue())) {
            contentApprove.setProcessResult(ApproveProcessResult.DISAGREE.getValue());
            if (Objects.nonNull(remark)) {
                contentApprove.setRemark(remark);
            }
            else {
                contentApprove.setRemark("将此申请终止");
            }
            content.setApproveStatus(ContentApproveStatus.REJECT.getValue());

        }
        else {
            contentApprove.setProcessResult(ApproveProcessResult.AGREE.getValue());
            content.setApproveStatus(ContentApproveStatus.PASS.getValue());
        }
        this.updateById(contentApprove);
        content.setApproveBy(user.getUsername());
        content.setApproveTime(LocalDateTime.now());
        content.updateBy(user.getUsername());
        //判断内容显示时间类型，更新内容显示时间
        if (content.getDisplayTimeType().equals(ContentDisplayTimeType.APPROVETIME.getValue())) {
            content.setDisplayTime(LocalDateTime.now());
        }
        contentService.updateById(content);
        //终止通过，则发布
        if (terminateOpe.equals(ApproveOpe.PASS.getValue())) {
            List<Long> contentIdList = new ArrayList<>();
            contentIdList.add(contentApprove.getContentId());
            try {
                publishService.publishContent(contentIdList, user);
            } catch (Exception e) {
                log.error("信息发布失败", e);
            }
            //同步审核通过的信息
            contentService.synchronousApproved(content.getContentId(), content.getCatalogId(), user);
        }
    }


    public void handleSynchronous(Long catalogId, String synchronousType, List<Long> contIds, LoginUser loginUser) throws TemplateException, IOException {
        //查询有没有当前站点的同步属性记录
        List<CmsSynchronous> targetSynchronous = targetIds(catalogId, synchronousType);
        if (!targetSynchronous.isEmpty()) {
            CopyContentDTO copyContentDTO = new CopyContentDTO();
            ArrayList<CopyContentCatalogDTO> copyContentCatalogDTOS = new ArrayList<>();
            for (CmsSynchronous synchronous : targetSynchronous) {
                ArrayList<Long> catalogIds = new ArrayList<>();
                CopyContentCatalogDTO copyContentCatalogDTO = new CopyContentCatalogDTO();
                if (synchronousType.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())) {
                    catalogIds.add(synchronous.getTargetCatalogId());
                } else {
                    catalogIds.add(synchronous.getSourceCatalogId());
                }
                copyContentCatalogDTO.setCatalogIds(catalogIds);
                copyContentCatalogDTO.setCopyType(Integer.valueOf(synchronous.getSynchronousType()));
                copyContentCatalogDTOS.add(copyContentCatalogDTO);
            }
            copyContentDTO.setOperator(loginUser);
            copyContentDTO.setCatalogIdList(copyContentCatalogDTOS);
            copyContentDTO.setContentIds(contIds);
            ArrayList<Long> pulling = this.contentService.pulling(copyContentDTO);
            if (!pulling.isEmpty()) {
                this.publishService.publishContent(pulling, loginUser);
            }
        }
    }


    public List<CmsSynchronous> targetIds(Long catalogId, String type) {
        return cmsSynchronousService.lambdaQuery()
                .eq(CmsSynchronous::getEnabledFlag, Status.ENABLE.getValue())
                .eq(CmsSynchronous::getSynchronousMode, type)
                .eq(CmsSynchronous::getSynchronousType,String.valueOf(ContentCopyType.Linkd))
                .eq(type.equals(SynchronousModeType.FORWARD_OR_SEND.getValue()), CmsSynchronous::getSourceCatalogId, catalogId)
                .eq(type.equals(SynchronousModeType.OBTAIN.getValue()), CmsSynchronous::getTargetCatalogId, catalogId)
                .list();
    }

}
