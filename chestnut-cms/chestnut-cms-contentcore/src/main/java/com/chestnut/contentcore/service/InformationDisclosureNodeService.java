package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.CmsInformationDisclosureNode;
import com.chestnut.contentcore.domain.dto.InformationDisclosureNodeDTO;
import groovyjarjarantlr4.runtime.tree.Tree;

import java.util.List;


/**
 * @author admin
 * @description 针对表【cms_infomation_disclosure_node(信息公开节点表)】的数据库操作Service
 * @createDate 2024-03-14 13:19:00
 */
public interface InformationDisclosureNodeService extends IService<CmsInformationDisclosureNode> {

    void addNode(InformationDisclosureNodeDTO dto);

    List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosureNode> nodes);
    void editNode(InformationDisclosureNodeDTO dto);

}
