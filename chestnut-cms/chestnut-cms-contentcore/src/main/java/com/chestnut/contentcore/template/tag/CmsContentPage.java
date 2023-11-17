package com.chestnut.contentcore.template.tag;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.staticize.FreeMarkerUtils;
import com.chestnut.common.staticize.core.TemplateContext;
import com.chestnut.common.staticize.enums.TagAttrDataType;
import com.chestnut.common.staticize.tag.AbstractListTag;
import com.chestnut.common.staticize.tag.TagAttr;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ContentDTO;
import com.chestnut.contentcore.fixed.config.SiteApiUrl;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.ConfigPropertyUtils;
import com.chestnut.contentcore.util.InternalUrlUtils;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@RequiredArgsConstructor
@Component
public class CmsContentPage extends AbstractListTag {
    private final IContentService contentService;
    private final ISiteService siteService;


    /**
     * 标签指令，在模板中使用<@content_previous_and_next_sections></@content_previous_and_next_sections>
     */
    @Override
    public String getTagName() {
        return "content_previous_and_next_sections";
    }

    /**
     * 标签名称
     */
    @Override
    public String getName() {
        return "内容上下篇标签";
    }

    /**
     * 标签描述
     */
    @Override
    public String getDescription() {
        return "这是一个获取同一栏目下内容上下篇的标签";
    }

    /**
     * 标签参数定义
     */
    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr("contentId", true, TagAttrDataType.INTEGER, "内容ID","当前文章的id"));
        tagAttrs.add(new TagAttr("type", true, TagAttrDataType.STRING, "类型", CmsContentClosestTag.TypeTagAttr.toTagAttrOptions(), CmsContentClosestTag.TypeTagAttr.Prev.name()));
        tagAttrs.add(new TagAttr("sort", false, TagAttrDataType.STRING, "排序方式", CmsContentTag.SortTagAttr.toTagAttrOptions(), CmsContentTag.SortTagAttr.Default.name()));
        return tagAttrs;
    }

    /**
     * 准备列表数据
     */
    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        List<String> dataList = new ArrayList<>();
        String contentId = attrs.get("contentId");
        String type = attrs.get("type");
        String sort = attrs.get("sort");
        if(StringUtils.isEmpty(sort)){
            sort = "Default";
        }
        CmsContent content = contentService.getById(contentId);
        CmsSite site = siteService.getSite(content.getSiteId());
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        //获取当前站点的url访问地址
        String apiUrl = ConfigPropertyUtils.getStringValue("SiteApiUrl", site.getConfigProps());
        if (StringUtils.isEmpty(apiUrl)) {
            apiUrl = SiteApiUrl.getValue();
        }
        String url = String.format("%scms/content/upAndDownPages?sort=%s&type=%s&contentId=%s&publishPipeCode=%s&preview=%s", apiUrl, sort, type, contentId,context.getPublishPipeCode(), context.isPreview());
        String html = String.format("<script language=\"javascript\" src=\"%s\"></script>", url);
        dataList.add(html);
        return TagPageData.of(dataList, dataList.size());
    }

}
