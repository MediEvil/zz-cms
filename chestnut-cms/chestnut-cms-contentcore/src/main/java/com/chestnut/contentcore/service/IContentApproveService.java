package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import freemarker.template.TemplateException;

import java.io.IOException;


public interface IContentApproveService extends IService<CmsContentApprove> {

    CmsContentApprove addContentApprove(Long contentId,Long approveId,String createBy);

    Page<ContentApproveDTO> getContentApproveHistoryList(Page page, String contentName, String username);

    void doApprove(WaitForApproveDTO waitForApproveDTO) throws TemplateException, IOException;

}
