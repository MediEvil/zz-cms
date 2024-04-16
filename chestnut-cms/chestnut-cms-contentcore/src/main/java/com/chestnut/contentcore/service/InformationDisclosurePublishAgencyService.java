package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.CmsInformationDisclosurePublishAgency;
import com.chestnut.contentcore.domain.dto.InformationDisclosurePublishAgencyDTO;

import java.util.List;


/**
 * @author admin
 * @description 针对表【cms_information_disclosure_publish_agency(信息公开发布机构表)】的数据库操作Service
 * @createDate 2024-03-14 13:19:00
 */
public interface InformationDisclosurePublishAgencyService extends IService<CmsInformationDisclosurePublishAgency> {

    void addPublishAgency(InformationDisclosurePublishAgencyDTO dto);

    void editPublishAgency(InformationDisclosurePublishAgencyDTO dto);

    List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosurePublishAgency> groups);

}
