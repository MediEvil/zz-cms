package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chestnut.common.domain.R;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsInformationDisclosureNode;
import com.chestnut.contentcore.domain.dto.InformationDisclosureNodeDTO;
import com.chestnut.contentcore.perms.InformationDisclosurePriv;
import com.chestnut.contentcore.service.InformationDisclosureNodeService;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.validator.LongId;
import lombok.RequiredArgsConstructor;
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

import java.util.List;
import java.util.Map;

@Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.InformationDisclosureView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/informationDisclosure/node")
public class NodeController extends BaseRestController {

    private final InformationDisclosureNodeService nodeService;


    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.NodeView)
    @GetMapping("/list")
    public R<?> getList(@RequestParam(value = "keyWord", required = false) String keyWord) {
        LambdaQueryWrapper<CmsInformationDisclosureNode> cc = new LambdaQueryWrapper<>();
        cc.like(StringUtils.isNotEmpty(keyWord), CmsInformationDisclosureNode::getNodeName, keyWord)
                .orderByDesc(CmsInformationDisclosureNode::getCreateTime);
        List<CmsInformationDisclosureNode> list = nodeService.list(cc);

        return this.bindDataTable(list);
    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getTreeData")
    public R<?> getTreeData(){
        List<CmsInformationDisclosureNode> list = nodeService.list();
        List<TreeNode<String>> treeData = nodeService.buildNodeTreeData(list);
        return R.ok(Map.of("rows", treeData));
    }


    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.NodeAdd)
    @Log(title = "新增节点", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> addNode(@RequestBody @Validated InformationDisclosureNodeDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        nodeService.addNode(dto);

        return R.ok();

    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getInfo/{nodeId}")
    public R<?> getNodeInfo(@PathVariable("nodeId") @LongId Long nodeId) {

        CmsInformationDisclosureNode byId = nodeService.getById(nodeId);
        if (!byId.getParentId().equals(0L)){
            CmsInformationDisclosureNode parent = nodeService.getById(byId.getParentId());
            byId.setParentName(parent.getNodeName());
        }
        return R.ok(byId);

    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.NodeEdit)
    @Log(title = "修改节点", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editNode(@RequestBody @Validated InformationDisclosureNodeDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        nodeService.editNode(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.NodeDelete)
    @Log(title = "删除节点", businessType = BusinessType.DELETE)
    @DeleteMapping("/{nodeId}")
    public R<?> deleteNode(@PathVariable("nodeId") @LongId Long nodeId) {

        nodeService.removeById(nodeId);

        return R.ok();

    }

}
