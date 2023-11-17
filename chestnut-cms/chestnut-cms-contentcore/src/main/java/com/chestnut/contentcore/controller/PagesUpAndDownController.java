package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.staticize.tag.TagAttrOption;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.dto.ContentDTO;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.util.InternalUrlUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/content")
public class PagesUpAndDownController {

    private final IContentService contentService;

    /**
     *！！！注意需要开放外网
     * @param sort (Recent 发布时间降序  View 浏览量降序 Default 排序时间降序)
     * @param type (Prev 上一篇 Next 下一篇  )
     * @param contentId (当前文章的id)
     * @return
     */
    @GetMapping("/upAndDownPages")
    public String pagesUpAndDown(String sort,String type,String contentId,String publishPipeCode,Boolean preview) {
        //参数sort
        boolean isNext = PagesUpAndDownController.TypeTagAttr.isNext(type);
        CmsContent content = this.contentService.getById(Long.parseLong(contentId));
        LambdaQueryWrapper<CmsContent> q = new LambdaQueryWrapper<CmsContent>()
                .eq(CmsContent::getCatalogId, content.getCatalogId());
        q.ne(CmsContent::getStatus,"40");
        q.isNotNull(CmsContent::getPublishDate);
        if ("Recent".equalsIgnoreCase(sort)) {
            q.gt(isNext, CmsContent::getPublishDate, content.getPublishDate());
            q.lt(!isNext, CmsContent::getPublishDate, content.getPublishDate());
            q.orderBy(true, isNext, CmsContent::getPublishDate);
        } else if("View".equalsIgnoreCase(sort)) {
            q.gt(isNext, CmsContent::getViewCount, content.getViewCount());
            q.lt(!isNext, CmsContent::getViewCount, content.getViewCount());
            q.orderBy(true, isNext, CmsContent::getViewCount);
        } else {
            q.gt(isNext, CmsContent::getSortFlag, content.getSortFlag());
            q.lt(!isNext, CmsContent::getSortFlag, content.getSortFlag());
            q.orderBy(true, isNext, CmsContent::getSortFlag);
        }
        Page<CmsContent> pageResult = this.contentService.page(new Page<>(1, 1, false), q);
        if (pageResult.getRecords().isEmpty()) {
            return "";
        }
        List<ContentDTO> dataList = pageResult.getRecords().stream().map(c -> {
            ContentDTO dto = ContentDTO.newInstance(c);
            dto.setLink(this.contentService.getContentLink(c, 1, publishPipeCode, preview));
            return dto;
        }).toList();
        String html = "";
        if(!dataList.isEmpty()){
            ContentDTO contentDTO = dataList.get(0);
            html = String.format("document.write('<a class=\"d-flex justify-content-between\" href=\"%s\" target=_self title=\"%s\">%s</a>');",
                    contentDTO.getLink(), contentDTO.getTitle(), contentDTO.getTitle());
        }
        return html;
    }
    enum TypeTagAttr {
        Prev("上一篇"), Next("下一篇");

        private final String desc;

        TypeTagAttr(String desc){
            this.desc = desc;
        }


        public static boolean isNext(String v) {
            return Next.name().equalsIgnoreCase(v);
        }
    }
}
