package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.CmsInformationDisclosureNode;
import com.chestnut.contentcore.domain.dto.InformationDisclosureGroupClassificationDTO;

import java.util.List;


/**
 * @author admin
 * @description 针对表【cms_information_disclosure_group_classification(信息公开组配分类表)】的数据库操作Service
 * @createDate 2024-03-14 13:19:00
 */
public interface InformationDisclosureGroupClassificationService extends IService<CmsInformationDisclosureGroupClassification> {

    void addGroupClassify(InformationDisclosureGroupClassificationDTO dto);

    List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosureGroupClassification> groups);

    void editGroupClassify(InformationDisclosureGroupClassificationDTO dto);

}
