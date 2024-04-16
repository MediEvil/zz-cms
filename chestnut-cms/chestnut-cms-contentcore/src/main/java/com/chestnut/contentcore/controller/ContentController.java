package com.chestnut.contentcore.controller;

import cn.dev33.satoken.annotation.SaMode;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.async.AsyncTask;
import com.chestnut.common.domain.R;
import com.chestnut.common.extend.annotation.XssIgnore;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.SortUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.core.impl.InternalDataType_Content;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.CmsCopyAuth;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ChangeContentAttrDTO;
import com.chestnut.contentcore.domain.dto.ComtentImportData;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.ContentDTO;
import com.chestnut.contentcore.domain.dto.ContentDeleteDTO;
import com.chestnut.contentcore.domain.dto.ContentDownloadDTO;
import com.chestnut.contentcore.domain.dto.ContentMergeDTO;
import com.chestnut.contentcore.domain.dto.CopyContentCatalogDTO;
import com.chestnut.contentcore.domain.dto.CopyContentDTO;
import com.chestnut.contentcore.domain.dto.MoveContentDTO;
import com.chestnut.contentcore.domain.dto.PublishContentDTO;
import com.chestnut.contentcore.domain.dto.SetTopContentDTO;
import com.chestnut.contentcore.domain.dto.SortContentDTO;
import com.chestnut.contentcore.domain.dto.SortDTO;
import com.chestnut.contentcore.domain.vo.ContentVO;
import com.chestnut.contentcore.domain.vo.ListContentVO;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.enums.CmsContentFieldOfSearch;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.ContentDeleteApproveFlag;
import com.chestnut.contentcore.enums.IsAsc;
import com.chestnut.contentcore.enums.ShareAndAcceptType;
import com.chestnut.contentcore.enums.SortType;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.enums.SubmissionTraceType;
import com.chestnut.contentcore.fixed.dict.ContentAttribute;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.listener.event.AfterContentEditorInitEvent;
import com.chestnut.contentcore.perms.CatalogPermissionType.CatalogPrivItem;
import com.chestnut.contentcore.perms.ContentCorePriv;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsCopyAuthService;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.service.IPublishService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.service.impl.ContentServiceImpl;
import com.chestnut.contentcore.user.preference.IncludeChildContentPreference;
import com.chestnut.contentcore.user.preference.ShowContentSubTitlePreference;
import com.chestnut.contentcore.util.CatalogUtils;
import com.chestnut.contentcore.util.CmsPrivUtils;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.system.domain.SysUser;
import com.chestnut.system.fixed.dict.EnableOrDisable;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.permission.PermissionUtils;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysDeptService;
import com.chestnut.system.service.ISysUserService;
import com.chestnut.system.validator.LongId;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * 内容管理控制器
 *
 * @author 兮玥
 * @email 190785909@qq.com
 */
@Priv(
        type = AdminUserType.TYPE,
        value = {ContentCorePriv.CatalogView, CmsPrivUtils.PRIV_SITE_VIEW_PLACEHOLDER},
        mode = SaMode.AND
)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/content")
public class ContentController extends BaseRestController {

    @Resource
    private IApproveService approveService;

    private final ICmsCopyAuthService cmsCopyAuthService;

    private final IContentApproveService contentApproveService;

    private final ISiteService siteService;

    private final ICatalogService catalogService;

    private final IContentService contentService;

    private final IPublishService publishService;

    private final ApplicationContext applicationContext;

    private final ISysUserService userService;

    private final ISysDeptService deptService;

    protected final Validator validator;

    private final IContentApproveHistoryService contentApproveHistoryService;

    /**
     * 合并内容
     *
     * @param dto
     * @return
     */
    @PostMapping("/mergeContentEditor")
    public R<?> mergeContentEditor(@RequestBody @Validated ContentMergeDTO dto) {
        // 获取文章内容类型
        IContentType ct = ContentCoreUtils.getContentType("article");
        Long catalogId = dto.getCatalogId();
        List<Long> contentIds = dto.getContentIds();

        // 排序内容
        List<CmsContent> list = this.contentService.lambdaQuery()
                .in(CmsContent::getContentId, contentIds)
                .last(dto.getSort() == 0 ? "ORDER BY create_time ASC" : "ORDER BY create_time DESC")
                .list();
        List<Long> sortedContentIds = list.stream()
                .map(CmsContent::getContentId)
                .collect(Collectors.toList());

        int informationInterval = dto.getInterval();
        StringJoiner magsJoiner = new StringJoiner("<br/>");

        for (int index = 0; index < sortedContentIds.size(); index++) {
            Long contentId = sortedContentIds.get(index);
            // 初始化编辑器内容
            ContentVO vo = ct.initEditor(catalogId, contentId);
            String contentHtml = vo.getContentHtml();

            // 添加标题和内容到StringJoiner中
            magsJoiner.add("<p style=\"text-align: center;\">" + vo.getTitle() + "</p>");
            magsJoiner.add(contentHtml);

            // 添加信息间隔行
            if (index < sortedContentIds.size() - 1) {
                for (int i = 0; i < informationInterval; i++) {
                    magsJoiner.add(""); // 添加空行
                }
            }
        }

        if (dto.getDelete() == 1) {
            // 删除原内容
            ContentDeleteDTO contentDeleteDTO = new ContentDeleteDTO();
            contentDeleteDTO.setContentIds(dto.getContentIds());

            // 下线被引用和链接的内容
            List<CmsContent> referencedContents = this.contentService.lambdaQuery()
                    .in(CmsContent::getCopyId, contentDeleteDTO.getContentIds())
                    .in(CmsContent::getCopyType, ContentCopyType.Quote, ContentCopyType.Linkd)
                    .list();
            List<Long> offlineContentIds = referencedContents.stream()
                    .map(CmsContent::getContentId)
                    .collect(Collectors.toList());
            this.contentService.offline(offlineContentIds, StpAdminUtil.getLoginUser());

            // 删除内容
            contentDeleteDTO.setOperator(StpAdminUtil.getLoginUser());
            this.contentService.deleteContents(contentDeleteDTO);
        }

        // 将拼接好的字符串返回
        String result = magsJoiner.toString();
        return R.ok(result);
    }

    /**
     * 返回呈送来源
     *
     * @param
     * @return
     */
    @GetMapping("/submissionTrace")
    public R<?> submissionTrace(@RequestParam("contentId") Long contentId, @RequestParam("type") Integer type) {
        // 创建一个StringBuilder对象来拼接最终的消息字符串
        StringBuilder messageBuilder = new StringBuilder();
        if (SubmissionTraceType.forwardOrSend == type) {
            List<CmsContent> list = this.contentService.lambdaQuery()
                    .eq(CmsContent::getCopyId, contentId)
                    .list();
            Set<Long> catalogLongs = new HashSet<>(); // 用于存储所有内容的祖籍栏目id
            Set<Long> siteLongs = new HashSet<>(); // 用于存储所有内容的站点id
            for (CmsContent content : list) {
                String catalogAncestors = content.getCatalogAncestors();
                String[] split = catalogAncestors.split(":");
                Arrays.stream(split)
                        .map(Long::parseLong)
                        .forEach(catalogLongs::add); // 将栏目id添加到集合中
                siteLongs.add(content.getSiteId()); // 将站点id添加到集合中
            }

            Map<Long, String> catalogListHashMap = this.catalogService.lambdaQuery()
                    .in(CmsCatalog::getCatalogId, catalogLongs)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(CmsCatalog::getCatalogId, CmsCatalog::getName)); // 获取全部的栏目名字，并将其转换为Map
            Map<Long, String> siteListHashMap = this.siteService.lambdaQuery()
                    .in(CmsSite::getSiteId, siteLongs)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(CmsSite::getSiteId, CmsSite::getName)); // 获取全部的站点信息，并将其转换为Map
            for (CmsContent content : list) {
                String catalogAncestors = content.getCatalogAncestors();
                String[] split = catalogAncestors.split(":");
                StringBuilder magsBuilder = new StringBuilder(); // 用于拼接栏目路径
                int lastIndex = split.length - 1; // 最后一个元素的索引位置
                for (int i = 0; i < split.length; i++) {
                    String catalogId = split[i];
                    Long id = Long.parseLong(catalogId);
                    String catalogName = catalogListHashMap.get(id);
                    if (catalogName != null) {
                        magsBuilder.append(catalogName);
                        if (i != lastIndex) { // 如果不是最后一个元素，则添加斜杠
                            magsBuilder.append("/");
                        }
                    }
                }
                String str = String.format("呈送<b>%s</b>至栏目：%s/%s</br>",
                        ContentCopyType.IsType(content.getCopyType()),
                        siteListHashMap.get(content.getSiteId()),
                        magsBuilder.toString()); // 构建消息字符串
                messageBuilder.append(str); // 将消息字符串添加到最终的消息中
            }
        }
        else {
            CmsContent contentSon = this.contentService.getById(contentId);
            CmsContent contentHost = this.contentService.getById(contentSon.getCopyId());
            Set<Long> catalogLongs = Arrays.stream(contentHost.getCatalogAncestors().split(":"))
                    .map(Long::parseLong)
                    .collect(Collectors.toSet()); // 获取栏目id并存储为集合
            Map<Long, String> catalogListHashMap = this.catalogService.lambdaQuery()
                    .in(CmsCatalog::getCatalogId, catalogLongs)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(CmsCatalog::getCatalogId, CmsCatalog::getName)); // 获取全部的栏目名字，并将其转换为Map

            String catalogAncestors = contentHost.getCatalogAncestors();
            String[] split = catalogAncestors.split(":");
            StringBuilder magsBuilder = new StringBuilder(); // 用于拼接栏目路径
            int lastIndex = split.length - 1; // 最后一个元素的索引位置
            for (int i = 0; i < split.length; i++) {
                String catalogId = split[i];
                Long id = Long.parseLong(catalogId);
                String catalogName = catalogListHashMap.get(id);
                if (catalogName != null) {
                    magsBuilder.append(catalogName);
                    if (i != lastIndex) { // 如果不是最后一个元素，则添加斜杠
                        magsBuilder.append("/");
                    }
                }
            }

            String str = String.format("来源于栏目：%s/%s</br>", this.siteService.getSite(contentHost.getSiteId()).getName(), magsBuilder); // 构建消息字符串
            messageBuilder.append(str); // 将消息字符串添加到最终的消息中
        }
        return R.ok(messageBuilder.toString()); // 返回最终的消息字符串
    }

    /**
     * 导入内容
     */
    @RequestMapping("/importData")
    public R<String> importData(MultipartFile file, Long catalogId) throws Exception {
        if (Objects.isNull(file) || file.isEmpty()) {
            return R.fail("Import file not exists!");
        }
        IContentType ct = ContentCoreUtils.getContentType("article");

        //获取当前栏目的基本数据（内容的相关站点信息）========begin=========
        CmsCatalog byCatalogId = catalogService.getById(catalogId);
        CmsContent contentBasicData = new CmsContent();
        contentBasicData.setSiteId(byCatalogId.getSiteId());
        contentBasicData.setCatalogId(byCatalogId.getCatalogId());
        contentBasicData.setCatalogAncestors(byCatalogId.getAncestors());
        contentBasicData.setTopCatalog(CatalogUtils.getTopCatalog(byCatalogId));
        contentBasicData.setDeptId(StpAdminUtil.getLoginUser().getDeptId());
        contentBasicData.setDeptCode(byCatalogId.getDeptCode());
        contentBasicData.setContentType("article");
        // 发布通道配置 =========begin=====
        // 获取初始化数据
        Long contentid = 0L;
        ContentVO vo = ct.initEditor(catalogId, contentid);
        vo.setShowSubTitle(ShowContentSubTitlePreference.getValue(StpAdminUtil.getLoginUser()));
        // 事件扩展
        this.applicationContext.publishEvent(new AfterContentEditorInitEvent(this, vo));
        Map<String, Map<String, Object>> publishPipProps = new HashMap<>();
        vo.getPublishPipeProps().forEach(prop -> {
            publishPipProps.put(prop.getPipeCode(), prop.getProps());
        });
        contentBasicData.setPublishPipeProps(publishPipProps);
        //配置发布通道
        contentBasicData.setPublishPipe(vo.getPublishPipe());
        // 发布通道配置 =========end=====
        //获取当前栏目的基本数据（内容的相关站点信息）========end=========
        StringWriter logWriter = new StringWriter();
        ContentServiceImpl.CmsContentReadListener cmsContentReadListener = new ContentServiceImpl.CmsContentReadListener(this.contentService, this.catalogService);
        cmsContentReadListener.setValidator(validator);
        cmsContentReadListener.setOperator(StpAdminUtil.getLoginUser().getUsername());
        cmsContentReadListener.setBasicData(contentBasicData);
        cmsContentReadListener.setLogWriter(logWriter);
        EasyExcel.read(file.getInputStream(), CmsContent.class, cmsContentReadListener)
                .locale(LocaleContextHolder.getLocale()).doReadAll();
        return R.ok(logWriter.toString());
    }

    /**
     * 导出模板
     */
    @RequestMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        exportExcel(Collections.emptyList(), ComtentImportData.class, response);
    }


    /**
     * 导出
     */
    @PostMapping("/download")
    public void download(@RequestBody ContentDownloadDTO dto, HttpServletResponse response) {
        IContentType ct = ContentCoreUtils.getContentType("article");
        List<Long> contentIds = dto.getContentIds();
        //如果选择内容导出
        if (contentIds != null && contentIds.size() != 0) {
            List<CmsContent> list = this.contentService.lambdaQuery()
                    .in(CmsContent::getContentId, contentIds).list();
            List<CmsContent> records = list.stream().map(content -> ct.articleDetails(content)).toList();
            this.exportExcel(records, CmsContent.class, response);
            return;

        }
        //查询条件导出
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        Integer pageSizeBegin = dto.getPageSizeBegin() - 1;
        int pageSizeEnd = dto.getPageSizeEnd() - pageSizeBegin;
        LambdaQueryChainWrapper<CmsContent> last = this.contentService.lambdaQuery()
                .eq(CmsContent::getSiteId, site.getSiteId())
                .eq(dto.getApproveStatus() != null, CmsContent::getApproveStatus, dto.getApproveStatus())
                .eq(dto.getCatalogId() != null, CmsContent::getCatalogId, dto.getCatalogId())
                .eq(StringUtils.isNotEmpty(dto.getStatus()), CmsContent::getStatus, dto.getStatus())
                .orderByDesc(CmsContent::getTopFlag).orderByDesc(CmsContent::getSortFlag)
                .ge(dto.getBeginTime() != null, CmsContent::getCreateTime, dto.getBeginTime())
                .le(dto.getEndTime() != null, CmsContent::getCreateTime, dto.getEndTime())
                .last("LIMIT " + pageSizeBegin + ", " + pageSizeEnd);
        String title = dto.getTitle();

        if (StringUtils.isNotEmpty(title)) {
            if (StringUtils.isEmpty(dto.getFieldOfSearch())) {
                dto.setFieldOfSearch(CmsContentFieldOfSearch.DEFAULT);
            }
            //如果检索关键字不为空就进行检索
            switch (dto.getFieldOfSearch()) {
                case CmsContentFieldOfSearch.DEFAULT:
                    last.and(qw -> qw
                            .like(CmsContent::getTitle, title)
                            .or()
                            .like(CmsContent::getAuthor, title)
                            .or()
                            .like(CmsContent::getSource, title)
                            .or()
                            .like(CmsContent::getCreateBy, title)
                            .or()
                            .like(CmsContent::getApproveBy, title)
                    );
                    break;
                case CmsContentFieldOfSearch.TITLE:
                    last.like(CmsContent::getTitle, title);
                    break;
                case CmsContentFieldOfSearch.AUTHOR:
                    last.like(CmsContent::getAuthor, title);
                    break;
                case CmsContentFieldOfSearch.SOURCE:
                    last.like(CmsContent::getSource, title);
                    break;
                case CmsContentFieldOfSearch.ENTERED_BY:
                    last.like(CmsContent::getEditor, title);
                    break;
                case CmsContentFieldOfSearch.REVIEWED_BY:
                    last.like(CmsContent::getApproveBy, title);
                    break;
            }

        }
        List<CmsContent> list = last.list();
        List<CmsContent> records = list.stream().map(ct::articleDetails).toList();
        this.exportExcel(records, CmsContent.class, response);

    }

    /**
     * 内容列表
     */
    @GetMapping("/list")
    public R<?> listData(@RequestParam(name = "catalogId", required = false) Long catalogId,
                         @RequestParam(name = "title", required = false, defaultValue = "") String title,
                         @RequestParam(name = "approveStatus", required = false) Integer approveStatus,
                         @RequestParam(name = "fieldOfSearch", required = false, defaultValue = "0") String fieldOfSearch,
                         @RequestParam(name = "contentType", required = false, defaultValue = "") String contentType,
                         @RequestParam(name = "status", required = false) String status,
                         @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                         @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime,
                         @RequestParam(value = "myContentFlag", required = false) String myContentFlag) {
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        if (IdUtils.validate(catalogId)) {
            if (!loginUser.hasPermission(CatalogPrivItem.View.getPermissionKey(catalogId))) {
                return this.bindDataTable(List.of());
            }

        }
        SysUser user = userService.getById(loginUser.getUserId());
        PageRequest pr = getPageRequest();
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        boolean includeChild = IncludeChildContentPreference.getValue(StpAdminUtil.getLoginUser());
        LambdaQueryChainWrapper<CmsContent> q = this.contentService.lambdaQuery()
                .eq(CmsContent::getSiteId, site.getSiteId())
                .eq(StringUtils.isNotEmpty(contentType), CmsContent::getContentType, contentType)
                .eq(approveStatus != null, CmsContent::getApproveStatus, approveStatus)
                .eq(StringUtils.isNotEmpty(status), CmsContent::getStatus, status)
                .ge(beginTime != null, CmsContent::getCreateTime, beginTime)
                .le(endTime != null, CmsContent::getCreateTime, endTime);

        if (StringUtils.isNotEmpty(title)) {
            //如果检索关键字不为空就进行检索
            switch (fieldOfSearch) {
                case CmsContentFieldOfSearch.DEFAULT:
                    q.and(qw -> qw
                            .like(CmsContent::getTitle, title)
                            .or()
                            .like(CmsContent::getAuthor, title)
                            .or()
                            .like(CmsContent::getSource, title)
                            .or()
                            .like(CmsContent::getCreateBy, title)
                            .or()
                            .like(CmsContent::getApproveBy, title)
                    );
                    break;
                case CmsContentFieldOfSearch.TITLE:
                    q.like(CmsContent::getTitle, title);
                    break;
                case CmsContentFieldOfSearch.AUTHOR:
                    q.like(CmsContent::getAuthor, title);
                    break;
                case CmsContentFieldOfSearch.SOURCE:
                    q.like(CmsContent::getSource, title);
                    break;
                case CmsContentFieldOfSearch.ENTERED_BY:
                    q.like(CmsContent::getEditor, title);
                    break;
                case CmsContentFieldOfSearch.REVIEWED_BY:
                    q.like(CmsContent::getApproveBy, title);
                    break;
            }

        }

        if (Objects.nonNull(myContentFlag) && myContentFlag.equals(YesOrNo.YES)) {
            q.like(CmsContent::getEditor, user.getNickName());
        }


        if (IdUtils.validate(catalogId)) {
            if (includeChild) {
                CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
                q.like(CmsContent::getCatalogAncestors, catalog.getAncestors());
            }
            else {
                q.eq(CmsContent::getCatalogId, catalogId);
            }
        }

        if (pr.getSort().isSorted()) {
            pr.getSort().forEach(order -> {
                SFunction<CmsContent, ?> sfunc = CmsContent.getSFunction(order.getProperty());
                if (Objects.nonNull(sfunc)) {
                    q.orderBy(true, order.getDirection() == Direction.ASC, sfunc);
                }
            });
        }
        else {
            q.orderByDesc(CmsContent::getTopFlag).orderByDesc(CmsContent::getSortFlag);
        }
        Page<CmsContent> page = q.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true));
        List<ListContentVO> list = new ArrayList<>();
        Map<Long, String> collect = this.catalogService.lambdaQuery().eq(CmsCatalog::getSiteId, site.getSiteId()).list().stream().collect(Collectors.toMap(CmsCatalog::getCatalogId, CmsCatalog::getName));

        page.getRecords().forEach(content -> {
            ListContentVO vo = new ListContentVO();
            BeanUtils.copyProperties(content, vo);
            //处理是否显示呈送=======================begin===================
            if (content.getCopyId() > 0l) {
                //不是本体
                vo.setSubmissionTrace(true);
            }
            else {
                //是本体查询有没有呈送痕迹
                boolean hasSubmissionTrace = this.contentService.lambdaQuery()
                        .eq(CmsContent::getCopyId, content.getContentId())
                        .exists();
                vo.setSubmissionTrace(hasSubmissionTrace);

            }
            if (!IdUtils.validate(catalogId)) {
                vo.setCatalogName(collect.get(content.getCatalogId()));
            }
            //处理是否显示呈送=======================end===================
            //筛选出审核不通过的信息，查询其审核信息
            if (Objects.nonNull(content.getApproveStatus()) && content.getApproveStatus().equals(ContentApproveStatus.REJECT.getValue())) {
                LambdaQueryWrapper<CmsContentApprove> cw = new LambdaQueryWrapper<>();
                cw.eq(CmsContentApprove::getContentId, content.getContentId())
                        .orderByDesc(CmsContentApprove::getCreateTime).last("limit 1");
                CmsContentApprove one = contentApproveService.getOne(cw);
                vo.setApproveRejectRemark(one.getRemark());
            }
            vo.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(content.getLogo()));
            vo.setFileSrc(InternalUrlUtils.getActualPreviewUrl(content.getFile()));
            vo.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
            vo.setInternalUrl(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentId()));

            list.add(vo);
        });
        return this.bindDataTable(list, (int) page.getTotal());
    }

    /**
     * 内容列表
     */
    @GetMapping("/pullListData")
    public R<?> pullListData(@RequestParam(name = "catalogId", required = false) Long catalogId,
                             @RequestParam(name = "siteId", required = false) Long siteId,
                             @RequestParam(name = "title", required = false, defaultValue = "") String title,
                             @RequestParam(name = "contentType", required = false, defaultValue = "") String contentType,
                             @RequestParam(name = "status", required = false) String status) {
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        if (!IdUtils.validate(catalogId)
                || !loginUser.hasPermission(CatalogPrivItem.View.getPermissionKey(catalogId))) {
            return this.bindDataTable(List.of());
        }
        PageRequest pr = getPageRequest();
        CmsSite site = this.siteService.getSite(siteId);
        boolean includeChild = IncludeChildContentPreference.getValue(StpAdminUtil.getLoginUser());
        LambdaQueryChainWrapper<CmsContent> q = this.contentService.lambdaQuery()
                .eq(CmsContent::getSiteId, site.getSiteId())
                .notIn(CmsContent::getStatus, ContentStatus.OFFLINE)
                .eq(StringUtils.isNotEmpty(contentType), CmsContent::getContentType, contentType)
                .like(StringUtils.isNotEmpty(title), CmsContent::getTitle, title)
                .eq(StringUtils.isNotEmpty(status), CmsContent::getStatus, status);
        if (includeChild) {
            CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
            q.like(CmsContent::getCatalogAncestors, catalog.getAncestors());
        }
        else {
            q.eq(CmsContent::getCatalogId, catalogId);
        }
        if (pr.getSort().isSorted()) {
            pr.getSort().forEach(order -> {
                SFunction<CmsContent, ?> sfunc = CmsContent.getSFunction(order.getProperty());
                if (Objects.nonNull(sfunc)) {
                    q.orderBy(true, order.getDirection() == Direction.ASC, sfunc);
                }
            });
        }
        else {
            q.orderByDesc(CmsContent::getTopFlag).orderByDesc(CmsContent::getSortFlag);
        }
        Page<CmsContent> page = q.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true));
        List<ListContentVO> list = new ArrayList<>();
        page.getRecords().forEach(content -> {
            ListContentVO vo = new ListContentVO();
            BeanUtils.copyProperties(content, vo);
            vo.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(content.getLogo()));
            vo.setFileSrc(InternalUrlUtils.getActualPreviewUrl(content.getFile()));
            vo.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
            vo.setInternalUrl(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentId()));
            list.add(vo);
        });
        return this.bindDataTable(list, (int) page.getTotal());
    }

    /**
     * 内容编辑数据初始化
     */
    @Log(title = "查看", businessType = BusinessType.OTHER)
    @GetMapping("/init/{catalogId}/{contentType}/{contentId}")
    public R<ContentVO> initContentEditor(@PathVariable("catalogId") @LongId Long catalogId,
                                          @PathVariable("contentType") String contentType,
                                          @PathVariable("contentId") Long contentId) {
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        // 获取初始化数据
        ContentVO vo = ct.initEditor(catalogId, contentId);
        vo.setShowSubTitle(ShowContentSubTitlePreference.getValue(StpAdminUtil.getLoginUser()));
        // 事件扩展
        this.applicationContext.publishEvent(new AfterContentEditorInitEvent(this, vo));

        return R.ok(vo);
    }


    @Log(title = "新增内容", businessType = BusinessType.INSERT)
    @XssIgnore
    @PostMapping
    public R<?> addContent(@RequestParam("contentType") String contentType, HttpServletRequest request)
            throws IOException {
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        IContent<?> content = ct.readRequest(request);
        CmsContent contentEntity = content.getContentEntity();
        content.setOperator(StpAdminUtil.getLoginUser());
        PermissionUtils.checkPermission(CatalogPrivItem.AddContent.getPermissionKey(content.getCatalogId()),
                content.getOperator());

        AsyncTask task = this.contentService.addContent(content);
        HashMap<String, Object> data = new HashMap<>();
        data.put("taskId", task.getTaskId());
        data.put("content", contentEntity);
        return R.ok(data);
    }


    @Log(title = "编辑内容", businessType = BusinessType.UPDATE)
    @XssIgnore
    @PutMapping
    public R<?> saveContent(@RequestParam("contentType") String contentType, HttpServletRequest request)
            throws IOException {
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        IContent<?> content = ct.readRequest(request);
        CmsContent contentEntity = content.getContentEntity();
        content.setOperator(StpAdminUtil.getLoginUser());
        //当前信息为链接内容时不可编辑
        if (content.getContentEntity().getCopyType() != null && ContentCopyType.IsLinkd(content.getContentEntity().getCopyType())) {
            return R.fail("当前信息不可编辑");
        }
        //权限校验
        PermissionUtils.checkPermission(CatalogPrivItem.EditContent.getPermissionKey(content.getCatalogId()),
                content.getOperator());
        AsyncTask task = this.contentService.saveContent(content);
        HashMap<String, Object> data = new HashMap<>();
        data.put("taskId", task.getTaskId());
        data.put("content", contentEntity);
        return R.ok(data);
    }

    @Log(title = "删除内容", businessType = BusinessType.DELETE)
    @DeleteMapping
    public R<?> deleteContent(@RequestBody @Validated ContentDeleteDTO dto) {
        List<CmsContent> cmsContents = this.contentService.listByIds(dto.getContentIds());
        //判断是否删除审核信息
        if (dto.getApproveInfoFlag().equals(ContentDeleteApproveFlag.NOTDELETE.getValue())) {
            cmsContents.removeIf(cmsContent -> Objects.nonNull(cmsContent.getApproveStatus()) && !cmsContent.getApproveStatus().equals(ContentApproveStatus.NOTAPPROVE.getValue()));
        }
        if (!cmsContents.isEmpty()) {
            List<Long> idList = cmsContents.stream().filter(cmsContent -> cmsContent.getStatus().equals(ContentStatus.PUBLISHED)).map(CmsContent::getContentId).toList();
            //删除之前先下线被引用和链接的内容
            ArrayList<Long> offlineContentIds = new ArrayList<>(idList);
            if (!offlineContentIds.isEmpty()) {
                List<CmsContent> list = this.contentService.lambdaQuery()
                        .in(CmsContent::getCopyId, offlineContentIds)
                        .in(CmsContent::getCopyType, ContentCopyType.Quote, ContentCopyType.Linkd)
                        .list();
                List<Long> offlineList = list.stream().map(CmsContent::getContentId).toList();
                if (!offlineList.isEmpty()) {
                    offlineContentIds.addAll(offlineList);
                }
                //同步下线所有的子体
                this.contentService.offline(offlineContentIds, StpAdminUtil.getLoginUser());
            }
            dto.setOperator(StpAdminUtil.getLoginUser());
            dto.setContentIds(cmsContents.stream().map(CmsContent::getContentId).toList());
            this.contentService.deleteContents(dto);

        }
        return R.ok();
    }

    /**
     * 发布内容
     */
    @Log(title = "发布内容", businessType = BusinessType.OTHER)
    @PostMapping("/publish")
    public R<String> publish(@RequestBody @Validated PublishContentDTO publishContentDTO) throws TemplateException, IOException {
        //如果当前信息需要审核，则只有在通过的状态下才可发布
        publishContentDTO.getContentIds().removeIf(contentId -> {
            CmsContent content = contentService.getById(contentId);
            return Objects.nonNull(content.getApproveStatus()) && !content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue());
        });
        this.publishService.publishContent(publishContentDTO.getContentIds(), StpAdminUtil.getLoginUser());
        return R.ok();
    }

    /**
     * 锁定内容
     */
    @Log(title = "锁定内容", businessType = BusinessType.UPDATE)
    @PostMapping("/lock/{contentId}")
    public R<String> lock(@PathVariable("contentId") @LongId Long contentId) {
        this.contentService.lock(contentId, StpAdminUtil.getLoginUser().getUsername());
        return R.ok(StpAdminUtil.getLoginUser().getUsername());
    }

    /**
     * 解锁内容
     */
    @Log(title = "解锁内容", businessType = BusinessType.UPDATE)
    @PostMapping("/unlock/{contentId}")
    public R<String> unLock(@PathVariable("contentId") @LongId Long contentId) {
        this.contentService.unLock(contentId, StpAdminUtil.getLoginUser().getUsername());
        return R.ok();
    }

    /**
     * 拉取内容
     */
    @Log(title = "拉取内容", businessType = BusinessType.UPDATE)
    @PostMapping("/pullContent")
    public R<?> pullContent(@RequestBody @Validated CopyContentDTO dto) throws TemplateException, IOException {
        CmsCatalog byId = catalogService.getById(dto.getSourceCatalogId());
        //获取所有目标站点
        List<Long> siteIds = dto.getTargetSiteIds();
        for (Long siteId : siteIds) {
            //如果是本站点的拉取操作就无需验证
            if (!(siteId.equals(byId.getSiteId()))) {
                List<CmsCopyAuth> cmsCopyAuths = cmsCopyAuthService.lambdaQuery()
                        .eq(CmsCopyAuth::getShareAndAcceptType, ShareAndAcceptType.SHARE.getValue())
                        .eq(CmsCopyAuth::getEnabledFlag, Status.ENABLE.getValue())
                        //当前内容拉取 查看当前栏目有没有共享目标站点
                        .eq(CmsCopyAuth::getTargetSiteId, siteId)
                        .eq(CmsCopyAuth::getSourceCatalogId, dto.getSourceCatalogId())
                        .list();
                if (cmsCopyAuths.isEmpty()) {
                    return R.fail("该栏目没有对本站点开放共享权限");
                }
            }
        }

        dto.setOperator(StpAdminUtil.getLoginUser());
        ArrayList<Long> pulling = this.contentService.pulling(dto);
        if (!pulling.isEmpty()) {
            this.publishService.publishContent(pulling, StpAdminUtil.getLoginUser());
        }
        return R.ok();
    }

    /**
     * 根据栏目Id获取栏目下的所有内容id
     *
     * @param sourceCatalogId
     * @return
     */
    private List<Long> retrieveAllContentIds(Long sourceCatalogId) {
        CmsCatalog byId = catalogService.getById(sourceCatalogId);
        List<CmsContent> contentList = contentService.lambdaQuery()
                .eq(CmsContent::getCatalogId, sourceCatalogId)
                .eq(CmsContent::getDeleted, Status.ENABLE.getValue())
                .eq(CmsContent::getSiteId, byId.getSiteId())
                .list();
        return contentList.stream().map(CmsContent::getContentId).collect(Collectors.toList());
    }

    /**
     * 呈送内容
     */
    @Log(title = "呈送内容", businessType = BusinessType.UPDATE)
    @PostMapping("/SubmitContent")
    public R<?> SubmitContent(@RequestBody @Validated CopyContentDTO dto) throws TemplateException, IOException {
        //查看有没有呈送或拉取权限（单个或多个内容操作）
        ArrayList<Long> longs = new ArrayList<>();
        List<CopyContentCatalogDTO> catalogIdList = dto.getCatalogIdList();
        for (CopyContentCatalogDTO copyContentCatalogDTO : catalogIdList) {
            longs.addAll(copyContentCatalogDTO.getCatalogIds());
        }
        //获取到所有的目标栏目
        List<CmsCatalog> list = catalogService.lambdaQuery().in(CmsCatalog::getCatalogId, longs).list();
        if (list.isEmpty()) {
            return R.fail("请选择目标站点");

        }
        //获取当前站点信息
        CmsCatalog byId = catalogService.getById(dto.getSourceCatalogId());
        for (CmsCatalog cmsCatalog : list) {
            //如果是本站点的拉取操作就无需验证
            if (!(cmsCatalog.getSiteId().equals(byId.getSiteId()))) {
                List<CmsCopyAuth> cmsCopyAuths = cmsCopyAuthService.lambdaQuery()
                        .eq(CmsCopyAuth::getShareAndAcceptType, ShareAndAcceptType.ACCEPT.getValue())
                        .eq(CmsCopyAuth::getEnabledFlag, Status.ENABLE.getValue())
                        //当前内容呈送 查看目標栏目有没有接收當前站点
                        .eq(CmsCopyAuth::getSourceCatalogId, cmsCatalog.getCatalogId())
                        .eq(CmsCopyAuth::getTargetSiteId, byId.getSiteId())
                        .list();
                if (cmsCopyAuths.isEmpty()) {
                    return R.fail("该站点没有对本栏目开放接受权限");
                }
            }
        }

        dto.setOperator(StpAdminUtil.getLoginUser());
        ArrayList<Long> pulling = this.contentService.pulling(dto);
        if (!pulling.isEmpty()) {
            this.publishService.publishContent(pulling, StpAdminUtil.getLoginUser());
        }
        return R.ok();
    }

    /**
     * 复制内容
     */
    @Log(title = "复制内容", businessType = BusinessType.UPDATE)
    @PostMapping("/copy")
    public R<?> copy(@RequestBody @Validated CopyContentDTO dto) {
        dto.setOperator(StpAdminUtil.getLoginUser());
        this.contentService.copy(dto);
        return R.ok();
    }

    /**
     * 转移内容
     */
    @Log(title = "转移内容", businessType = BusinessType.UPDATE)
    @PostMapping("/move")
    public R<?> move(@RequestBody @Validated MoveContentDTO dto) {
        List<Long> contentIds = dto.getContentIds();
        List<CmsContent> list = contentService.lambdaQuery().in(CmsContent::getContentId, contentIds).list();
        for (CmsContent content : list) {
            if (content.getApproveStatus() == ContentApproveStatus.WAITAPPROVED.getValue()) {
                return R.ok("审核中信息无法转移");
            }
        }

        dto.setOperator(StpAdminUtil.getLoginUser());
        this.contentService.move(dto);
        return R.ok();
    }

    /**
     * 置顶
     */
    @Log(title = "置顶", businessType = BusinessType.UPDATE)
    @PostMapping("/set_top")
    public R<?> setTop(@RequestBody @Validated SetTopContentDTO dto) {
        dto.setOperator(StpAdminUtil.getLoginUser());
        this.contentService.setTop(dto);

        return R.ok();
    }

    /**
     * 取消置顶
     */
    @Log(title = "取消置顶", businessType = BusinessType.UPDATE)
    @PostMapping("/cancel_top")
    public R<?> cancelTop(@RequestBody @NotEmpty List<Long> contentIds) {
        this.contentService.cancelTop(contentIds, StpAdminUtil.getLoginUser());
        return R.ok();
    }

    /**
     * 排序
     */
    @Log(title = "排序", businessType = BusinessType.UPDATE)
    @PostMapping("/sort")
    public R<?> sort(@RequestBody @Validated SortContentDTO dto) {
        dto.setOperator(StpAdminUtil.getLoginUser());
        this.contentService.sort(dto);
        return R.ok();
    }

    /**
     * 获取排序内容
     */
    @GetMapping("/listSort")
    public R<?> listSort(@RequestParam(name = "catalogId", required = false) Long catalogId,
                         @RequestParam(name = "beginNumber", required = false, defaultValue = "0") Integer beginNumber,
                         @RequestParam(name = "endNumbers", required = false, defaultValue = "10") Integer endNumbers) {
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        // 查询符合条件的内容列表
        List<CmsContent> list = contentService.lambdaQuery()
                .eq(CmsContent::getSiteId, site.getSiteId())
                .eq(CmsContent::getCatalogId, catalogId)
                .orderByDesc(CmsContent::getTopFlag)
                .orderByDesc(CmsContent::getSortFlag)
                .last("LIMIT " + beginNumber + ", " + endNumbers).list();
        return R.ok(list);
    }

    /**
     * 排序内容
     */
    @Log(title = "内容排序", businessType = BusinessType.UPDATE)
    @PostMapping("/sortByContents")
    public R<?> contentSort(@RequestBody @Validated SortDTO dto) {
        List<CmsContent> contents = dto.getContents();
        contentService.updateBatchById(contents);
        return R.ok();
    }

    /**
     * 重新排序内容
     */
    @Log(title = "排序", businessType = BusinessType.UPDATE)
    @PostMapping("/Reorder")
    public R<?> Reorder(@RequestBody @Validated SortDTO dto) {
        // 获取目录ID和当前站点信息
        Long catalogId = dto.getCatalogId();
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());

        // 查询符合条件的内容列表
        LambdaQueryChainWrapper<CmsContent> q = contentService.lambdaQuery()
                .eq(CmsContent::getSiteId, site.getSiteId())
                .eq(CmsContent::getCatalogId, catalogId);

        // 根据排序类型进行排序
        if (SortType.TIME_SORTING.getValue().equals(dto.getSortType())) {
            // 按创建时间排序
            if (IsAsc.ASC.getValue().equals(dto.getIsAsc())) {
                // 升序
                q.orderByAsc(CmsContent::getCreateTime);
            }
            else {
                // 降序
                q.orderByDesc(CmsContent::getCreateTime);
            }
        }
        else {
            // 按标题排序
            if (IsAsc.ASC.getValue().equals(dto.getIsAsc())) {
                // 升序
                q.orderByAsc(CmsContent::getTitle);
            }
            else {
                // 降序
                q.orderByDesc(CmsContent::getTitle);
            }
        }
        // 获取排序后的内容列表
        List<CmsContent> list = q.list();
        // 更新排序标识并批量更新内容
        for (CmsContent content : list) {
            content.setSortFlag(SortUtils.getDefaultSortValue());
        }
        contentService.updateBatchById(list);

        // 返回操作成功信息
        return R.ok();
    }

    /**
     * 下线
     */
    @Log(title = "下线内容", businessType = BusinessType.UPDATE)
    @PostMapping("/offline")
    public R<?> offline(@RequestBody @NotEmpty List<Long> contentIds) {
        contentIds.forEach(contentId -> {
            CmsContent byId = contentService.getById(contentId);
            if (byId.getStatus().equals(ContentStatus.DRAFT) || byId.getStatus().equals(ContentStatus.OFFLINE)) {
                throw new RuntimeException("初稿或已下线的内容不可重复下线");
            }
        });
        this.contentService.offline(contentIds, StpAdminUtil.getLoginUser());
        List<CmsContent> list = this.contentService.lambdaQuery()
                .in(CmsContent::getCopyId, contentIds)
                .in(CmsContent::getCopyType, ContentCopyType.Quote, ContentCopyType.Linkd)
                .list();
        List<Long> offlineList = list.stream().map(CmsContent::getContentId).toList();
        //同步下线所有的子体
        if (!offlineList.isEmpty()) {
            this.contentService.offline(offlineList, StpAdminUtil.getLoginUser());
        }
        //获取所有链接子体并删除
        List<Long> listLink = list.stream().filter(c -> c.getCopyType().equals(ContentCopyType.Linkd)).map(CmsContent::getContentId).toList();
        if (!listLink.isEmpty()) {
            this.contentService.deleteContentsByIds(listLink);
        }

        return R.ok();
    }

    /**
     * 待发布
     */
    @Log(title = "待发布内容", businessType = BusinessType.UPDATE)
    @PostMapping("/to_publish")
    public R<?> toPublish(@RequestBody @NotEmpty List<Long> contentIds) {
        this.contentService.toPublish(contentIds, StpAdminUtil.getLoginUser());
        return R.ok();
    }

    /**
     * 归档
     */
    @Log(title = "归档内容", businessType = BusinessType.UPDATE)
    @PostMapping("/archive")
    public R<?> archive(@RequestBody @NotEmpty List<Long> contentIds) {
        this.contentService.archive(contentIds, StpAdminUtil.getLoginUser());
        return R.ok();
    }

    @Log(title = "添加内容属性", businessType = BusinessType.UPDATE)
    @PostMapping("/attr")
    public R<?> addContentsAttribute(@RequestBody @Validated ChangeContentAttrDTO dto) {
        this.contentService.listByIds(dto.getContentIds()).forEach(content -> {
            int attributes = ContentAttribute.append(content.getAttributes(), ContentAttribute.bit(dto.getAttr()));
            this.contentService.lambdaUpdate().set(CmsContent::getAttributes, attributes).eq(CmsContent::getContentId, content.getContentId()).update();
        });
        return R.ok();
    }

    @Log(title = "移除内容属性", businessType = BusinessType.UPDATE)
    @DeleteMapping("/attr")
    public R<?> removeContentsAttribute(@RequestBody @Validated ChangeContentAttrDTO dto) {
        this.contentService.listByIds(dto.getContentIds()).forEach(content -> {
            int attributes = ContentAttribute.remove(content.getAttributes(), ContentAttribute.bit(dto.getAttr()));
            this.contentService.lambdaUpdate().set(CmsContent::getAttributes, attributes).eq(CmsContent::getContentId, content.getContentId()).update();
        });
        return R.ok();
    }

    /**
     * 检查重复
     *
     * @param
     * @return
     */
    @GetMapping("/checkRepeat")
    public R<?> checkTitleRepeat(@RequestParam("title") String title) {

        CmsSite currentSite = siteService.getCurrentSite(ServletUtils.getRequest());
        LambdaQueryWrapper<CmsContent> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsContent::getTitle, title)
                .eq(CmsContent::getSiteId, currentSite.getSiteId());
        long count = contentService.count(cq);
        if (count > 0) {
            return R.fail("当前标题已经存在！");
        }
        return R.ok("当前标题没有重复！");
    }

    @Log(title = "发起审批")
    @PostMapping("/approve")
    public R<?> approveContent(@RequestBody List<ContentDTO> dtos) {
        dtos.forEach(dto -> {

            dto.setCreateBy(StpAdminUtil.getLoginUser());
            CmsContent byId = contentService.getById(dto.getContentId());
            //验证内容状态
            if (byId.getStatus().equals(ContentStatus.TO_PUBLISHED) || byId.getStatus().equals(ContentStatus.PUBLISHED)) {
                throw new RuntimeException("处在待发布或已发布状态的内容，无法提交审批");
            }
            //验证流程状态
            CmsCatalog catalog = catalogService.getById(byId.getCatalogId());
            Long approveId = catalog.getApproveId();
            if (Objects.nonNull(approveId) && catalog.getApproveFlag().equals(YesOrNo.YES)) {
                CmsApprove approve = approveService.getById(approveId);
                if (approve.getStatus().equals(EnableOrDisable.DISABLE)) {
                    throw new RuntimeException("当前绑定流程已冻结，无法提交审批");
                }
            }
            //验证是否存在正在进行的流程
            LambdaQueryWrapper<CmsContentApprove> cq = new LambdaQueryWrapper<>();
            cq.eq(CmsContentApprove::getContentId, dto.getContentId());
            cq.eq(CmsContentApprove::getProcessStatus, ApproveProcessStatus.PROCESSING.getValue());
            long count = contentApproveService.count(cq);
            if (count > 0) {
                throw new RuntimeException("当前内容正在审批中，无法重复提交");
            }

        });

        contentService.addContentApprove(dtos);

        return R.ok();
    }

    /**
     * 重新申请
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @PostMapping("/reApprove")
    public R<?> reApprove(@RequestBody ContentApproveDTO dto) {

        CmsContentApprove byId = contentApproveService.getById(dto.getContentApproveId());
        CmsContentApproveHistory byId1 = contentApproveHistoryService.getById(byId.getLastHistoryId());

        if (!byId.getProcessStatus().equals(ApproveProcessStatus.RETURNED) && !byId1.getApproveLevel().equals(0)) {
            return R.fail("当前流程不可重新申请");
        }

        dto.setOperator(StpAdminUtil.getLoginUser());
        contentService.reApprove(dto);

        return R.ok();

    }


    /**
     * 取消申请
     *
     * @param contentApproveId
     * @return
     */
    @Priv(type = AdminUserType.TYPE)
    @DeleteMapping("/cancelApprove")
    public R<?> cancelApprove(@RequestParam("contentApproveId") Long contentApproveId) {

        CmsContentApprove byId = contentApproveService.getById(contentApproveId);
        CmsContentApproveHistory byId1 = contentApproveHistoryService.getById(byId.getLastHistoryId());
        if (!byId.getProcessStatus().equals(ApproveProcessStatus.RETURNED) && !byId1.getApproveLevel().equals(0)) {
            return R.fail("当前流程不可取消申请");
        }

        contentApproveService.removeById(contentApproveId);

        return R.ok();

    }


    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getUserList")
    public R<?> getUserList(String keyWord, String type, Long deptId) {
        PageRequest pr = this.getPageRequest();
        LambdaQueryChainWrapper<SysUser> sysUserLambdaQueryChainWrapper = userService.lambdaQuery();
        if (type.equals("userName")) {
            sysUserLambdaQueryChainWrapper.like(Objects.nonNull(keyWord), SysUser::getUserName, keyWord);
        }
        else if (type.equals("nickName")) {
            sysUserLambdaQueryChainWrapper.like(Objects.nonNull(keyWord), SysUser::getNickName, keyWord);
        }
        else {
            sysUserLambdaQueryChainWrapper.like(Objects.nonNull(keyWord), SysUser::getUserName, keyWord);
            sysUserLambdaQueryChainWrapper.or();
            sysUserLambdaQueryChainWrapper.like(Objects.nonNull(keyWord), SysUser::getNickName, keyWord);
        }
        sysUserLambdaQueryChainWrapper.eq(IdUtils.validate(deptId), SysUser::getDeptId, deptId);
        sysUserLambdaQueryChainWrapper.orderByDesc(SysUser::getUserId);
        Page<SysUser> page = sysUserLambdaQueryChainWrapper.page(new Page<>(pr.getPageNumber(), pr.getPageSize()));
        page.getRecords().forEach(u -> {
            this.deptService.getDept(u.getDeptId()).ifPresent(d -> u.setDeptName(d.getDeptName()));
        });
        return bindDataTable(page);
    }
}
