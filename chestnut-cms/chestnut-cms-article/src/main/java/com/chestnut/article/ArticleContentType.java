package com.chestnut.article;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chestnut.article.domain.CmsArticleDetail;
import com.chestnut.article.domain.dto.ArticleDTO;
import com.chestnut.article.domain.vo.ArticleVO;
import com.chestnut.article.mapper.CmsArticleDetailMapper;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.JacksonUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.core.IPublishPipeProp.PublishPipePropUseType;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsInformationDisclosureBasicSetting;
import com.chestnut.contentcore.domain.CmsPublishPipe;
import com.chestnut.contentcore.domain.dto.PublishPipeProp;
import com.chestnut.contentcore.domain.vo.ContentVO;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.ContentOpType;
import com.chestnut.contentcore.fixed.dict.ContentAttribute;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.mapper.CmsContentMapper;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.IPublishPipeService;
import com.chestnut.contentcore.service.InformationDisclosureBasicSettingService;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.system.fixed.dict.YesOrNo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component(IContentType.BEAN_NAME_PREFIX + ArticleContentType.ID)
@RequiredArgsConstructor
public class ArticleContentType implements IContentType {

    public final static String ID = "article";

    private final static String NAME = "{CMS.CONTENTCORE.CONTENT_TYPE." + ID + "}";

    private final CmsContentMapper contentMapper;

    private final CmsArticleDetailMapper articleMapper;

    private final ICatalogService catalogService;

    private final IPublishPipeService publishPipeService;

    private final InformationDisclosureBasicSettingService basicSettingService;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getComponent() {
        return "cms/article/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new ArticleContent();
    }

    @Override
    public IContent<?> loadContent(CmsContent xContent) {
        ArticleContent articleContent = new ArticleContent();
        articleContent.setContentEntity(xContent);
        CmsArticleDetail articleDetail = this.articleMapper.selectById(xContent.getContentId());
        articleContent.setExtendEntity(articleDetail);
        return articleContent;
    }

    /**
     * 导入时初始化数据
     * @param Content
     * @return
     * @throws IOException
     */
    @Override
    public IContent<?> importReadRequest(CmsContent Content) throws IOException {
        //内容详情
        CmsArticleDetail extendEntity = new CmsArticleDetail();
        extendEntity.setContentId(Content.getContentId());
        extendEntity.setSiteId(Content.getSiteId());
        extendEntity.setContentHtml(Content.getContent());
        ArticleContent content = new ArticleContent();
        content.setContentEntity(Content);
        content.setExtendEntity(extendEntity);
        content.setParams(Content.getParams());
        return content;
    }
    @Override
    public IContent<?> readRequest(HttpServletRequest request) throws IOException {
        ArticleDTO dto = JacksonUtils.from(request.getInputStream(), ArticleDTO.class);
        CmsContent contentEntity;
        if (dto.getOpType() == ContentOpType.UPDATE) {
            contentEntity = this.contentMapper.selectById(dto.getContentId());

            Assert.notNull(contentEntity,
                    () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", dto.getContentId()));
                if (ContentCopyType.IsQuote(Integer.valueOf(contentEntity.getCopyType()))) {
                    //如果是引用的信息
                    contentEntity = this.contentMapper.selectById(contentEntity.getCopyId());
                    contentEntity.setIsUpdateQuote(true);
                    Assert.notNull(contentEntity,
                            () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", dto.getContentId()));
                    dto.setStatus(contentEntity.getStatus());
                    dto.setContentId(contentEntity.getContentId());
                    dto.setCatalogId(contentEntity.getCatalogId());

                }else {
                    contentEntity.setIsUpdateQuote(false);
                }

        } else {
            contentEntity = new CmsContent();
            contentEntity.setIsUpdateQuote(false);

        }
        BeanUtils.copyProperties(dto, contentEntity);
        CmsCatalog catalog = this.catalogService.getCatalog(dto.getCatalogId());
        contentEntity.setSiteId(catalog.getSiteId());
        contentEntity.setAttributes(ContentAttribute.convertInt(dto.getAttributes()));

        // 发布通道配置
        Map<String, Map<String, Object>> publishPipProps = new HashMap<>();
        dto.getPublishPipeProps().forEach(prop -> {
            publishPipProps.put(prop.getPipeCode(), prop.getProps());
        });
        contentEntity.setPublishPipeProps(publishPipProps);
        contentEntity.setContent(dto.getContentHtml());
        CmsArticleDetail extendEntity = new CmsArticleDetail();
        BeanUtils.copyProperties(dto, extendEntity);
        ArticleContent content = new ArticleContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(extendEntity);
        content.setParams(dto.getParams());
//        if (content.hasExtendEntity() && StringUtils.isEmpty(extendEntity.getContentHtml())) {
//            throw CommonErrorCode.NOT_EMPTY.exception("contentHtml");
//        }
        return content;
    }



    /**
     * 根据文章获取文章详情信息
     * @param cmsContent
     * @return
     */
    @Override
    public CmsContent articleDetails(CmsContent cmsContent) {

        CmsArticleDetail cmsArticleDetail = articleMapper.selectById(cmsContent.getContentId());
        if(cmsArticleDetail!=null){
            cmsContent.setContent(cmsArticleDetail.getContentHtml());
        }

        return cmsContent;
    }
    /**
     * 根据文章新增文章详情信息
     * @param cmsContent
     * @return
     */
    @Override
    public void addArticle(CmsContent cmsContent) {
        CmsArticleDetail cmsArticleDetail = new CmsArticleDetail();
        cmsArticleDetail.setContentId(cmsContent.getContentId());
        cmsArticleDetail.setSiteId(cmsContent.getSiteId());
        cmsArticleDetail.setContentHtml(cmsContent.getContent());
        int insert = articleMapper.insert(cmsArticleDetail);

    }


    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", catalogId));
        List<CmsPublishPipe> publishPipes = this.publishPipeService.getPublishPipes(catalog.getSiteId());
        ArticleVO vo;
        if (IdUtils.validate(contentId)) {
            CmsContent contentEntity = this.contentMapper.selectById(contentId);
            Assert.notNull(contentEntity, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
            //如果当前修改的信息为引用或者是链接那就返回给前端主体的内容详情
            boolean flag = ContentCopyType.IsLinkd(Integer.valueOf(contentEntity.getCopyType()));
            CmsArticleDetail extendEntity = this.articleMapper.selectById(contentId);
            CmsArticleDetail cmsArticleDetail = this.articleMapper.selectById(contentEntity.getCopyId());
            vo = ArticleVO.newInstance(contentEntity, extendEntity);
            if(flag){
                vo.setContentHtml(cmsArticleDetail.getContentHtml());
            }
            vo.setInformationDisclosureFlag(contentEntity.getInformationDisclosureFlag());
            if (StringUtils.isNotEmpty(vo.getLogo())) {
                vo.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(vo.getLogo()));
            }
            if (StringUtils.isNotEmpty(vo.getAudio())) {
                vo.setAudioSrc(InternalUrlUtils.getActualPreviewUrl(vo.getAudio()));
            }
            if (StringUtils.isNotEmpty(vo.getFile())) {
                vo.setFileSrc(InternalUrlUtils.getActualPreviewUrl(vo.getFile()));
            }
            // 发布通道模板数据
            List<PublishPipeProp> publishPipeProps = this.publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                    PublishPipePropUseType.Content, contentEntity.getPublishPipeProps());
            vo.setPublishPipeProps(publishPipeProps);
        } else {
            vo = new ArticleVO();
            vo.setContentId(IdUtils.getSnowflakeId());
            vo.setCatalogId(catalog.getCatalogId());
            vo.setContentType(ID);
            // 发布通道初始数据
            vo.setPublishPipe(publishPipes.stream().map(CmsPublishPipe::getCode).toArray(String[]::new));
            // 发布通道模板数据
            List<PublishPipeProp> publishPipeProps = this.publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                    PublishPipePropUseType.Content, null);
            vo.setPublishPipeProps(publishPipeProps);
        }
        vo.setCatalogInformationDisclosureFlag(catalog.getInformationDisclosureFlag());
        if (catalog.getInformationDisclosureFlag().equals(YesOrNo.YES)){
            vo.setCatalogInformationDisclosureValidityFlag(catalog.getInformationDisclosureValidityFlag());
            vo.setCatalogInformationDisclosureFivePublicFlag(catalog.getInformationDisclosureFivePublicFlag());
            vo.setCatalogInformationDisclosureProjectFlag(catalog.getInformationDisclosureProjectFlag());
            vo.setCatalogInformationDisclosureStandardCodeFlag(catalog.getInformationDisclosureStandardCodeFlag());
            if (Objects.nonNull(catalog.getDisclosureGroupClassId()) && Objects.nonNull(catalog.getDisclosureGroupClassName())){
                vo.setDisclosureGroupClassId(catalog.getDisclosureGroupClassId());
                vo.setDisclosureGroupClassName(catalog.getDisclosureGroupClassName());
            }
            if (Objects.nonNull(catalog.getDisclosureNodeId()) && Objects.nonNull(catalog.getDisclosureNodeName())){
                vo.setDisclosureNodeId(catalog.getDisclosureNodeId());
                vo.setDisclosureNodeName(catalog.getDisclosureNodeName());
            }
        }
        vo.setBasicSetting(basicSettingService.list().get(0));
        vo.setCatalogName(catalog.getName());
        return vo;
    }

    @Override
    public void recover(Long contentId) {
        this.articleMapper.recoverById(contentId);
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.articleMapper.deleteLogicDeletedById(contentId);
    }
}
