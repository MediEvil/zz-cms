package com.chestnut.article.template.tag;


import com.chestnut.common.staticize.enums.TagAttrDataType;
import com.chestnut.common.staticize.tag.AbstractTag;
import com.chestnut.common.staticize.tag.TagAttr;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.mapper.CmsContentMapper;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class CmsTitleTag extends AbstractTag {

    public static final String TAG_NAME = "cms_title";
    public final static String NAME = "{FREEMARKER.TAG.NAME." + TAG_NAME + "}";
    public final static String DESC = "{FREEMARKER.TAG.DESC." + TAG_NAME + "}";


    public static final String TagAttr_ContentId = "contentId";

    public static final String TagAttr_Page = "page";

    public static final String TemplateVariable_ContentTitle = "ContentTitle";

    // CKEditor5: <div class="page-break" style="page-break-after:always;"><span style="display:none;">&nbsp;</span></div>
//	private static final String PAGE_BREAK_SPLITER = "<div[^>]+class=['\"]page-break['\"].*?</div>";
    private static final String PAGE_BREAK_SPLITER = "__XY_UEDITOR_PAGE_BREAK__";


    private final CmsContentMapper contentMapper;


    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(TagAttr_ContentId, true, TagAttrDataType.INTEGER, "文章内容ID"));
        tagAttrs.add(new TagAttr(TagAttr_Page, false, TagAttrDataType.BOOLEAN, "是否分页，默认false"));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException, IOException {
        String titleHtml ;
        long contentId = MapUtils.getLongValue(attrs, TagAttr_ContentId, 0);
        if (contentId <= 0) {
            throw new TemplateException("Invalid contentId: " + contentId, env);
        }
        CmsContent content = this.contentMapper.selectById(contentId);
        titleHtml = content.getTitleHtml();


        return Map.of(TemplateVariable_ContentTitle, this.wrap(env, titleHtml));
    }

    @Override
    public String getTagName() {
        return TAG_NAME;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESC;
    }

}
