package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chestnut.common.domain.R;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.CmsInformationDisclosureNode;
import com.chestnut.contentcore.domain.dto.InformationDisclosureGroupClassificationDTO;
import com.chestnut.contentcore.enums.GroupClassificationFieldOfSearch;
import com.chestnut.contentcore.perms.InformationDisclosurePriv;
import com.chestnut.contentcore.service.InformationDisclosureGroupClassificationService;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.validator.LongId;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/cms/informationDisclosure/group")
public class GroupClassificationController extends BaseRestController {

    private final InformationDisclosureGroupClassificationService groupClassificationService;

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.GroupClassificationView)
    @GetMapping("/list")
    public R<?> getList(@RequestParam(value = "keyWord", required = false) String keyWord,
                        @RequestParam(value = "searchArea", defaultValue = "0") String searchArea) {

        LambdaQueryWrapper<CmsInformationDisclosureGroupClassification> cc = new LambdaQueryWrapper<>();
        //判断其搜索范围
        if (StringUtils.isNotEmpty(keyWord)) {
            switch (searchArea) {
                case GroupClassificationFieldOfSearch.ALL:
                    cc.and(c -> c.
                            like(CmsInformationDisclosureGroupClassification::getClassifyName, keyWord)
                            .or()
                            .like(CmsInformationDisclosureGroupClassification::getClassifyCode, keyWord)
                            .or()
                            .like(CmsInformationDisclosureGroupClassification::getFileType, keyWord)
                            .or()
                            .like(CmsInformationDisclosureGroupClassification::getSourceClassifyCode, keyWord)
                    );
                    break;
                case GroupClassificationFieldOfSearch.CLASSIFYNAME:
                    cc.like(CmsInformationDisclosureGroupClassification::getClassifyName, keyWord);
                    break;
                case GroupClassificationFieldOfSearch.CLASSIFYCODE:
                    cc.like(CmsInformationDisclosureGroupClassification::getClassifyCode, keyWord);
                    break;
                case GroupClassificationFieldOfSearch.FILETYPE:
                    cc.like(CmsInformationDisclosureGroupClassification::getFileType, keyWord);
                    break;
                case GroupClassificationFieldOfSearch.SOURCECLASSIFYCODE:
                    cc.like(CmsInformationDisclosureGroupClassification::getSourceClassifyCode, keyWord);
            }
        }
        List<CmsInformationDisclosureGroupClassification> list = groupClassificationService.list(cc);

        return this.bindDataTable(list);
    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getTreeData")
    public R<?> getTreeData(){
        List<CmsInformationDisclosureGroupClassification> list = groupClassificationService.list();
        List<TreeNode<String>> treeData = groupClassificationService.buildNodeTreeData(list);
        return R.ok(Map.of("rows", treeData));
    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.GroupClassificationAdd)
    @Log(title = "新增组配分类", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> addGroupClassificaTion(@RequestBody InformationDisclosureGroupClassificationDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        groupClassificationService.addGroupClassify(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getInfo/{groupId}")
    public R<?> getInfo(@PathVariable("groupId") @LongId Long groupId) {

        CmsInformationDisclosureGroupClassification byId = groupClassificationService.getById(groupId);
        if (!byId.getParentId().equals(0L)){
            CmsInformationDisclosureGroupClassification parent = groupClassificationService.getById(byId.getParentId());
            byId.setParentName(parent.getClassifyName());
        }

        return R.ok(byId);

    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.GroupClassificationEdit)
    @Log(title = "修改组配分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editGroupClassificaTion(@RequestBody InformationDisclosureGroupClassificationDTO dto) {

        dto.setOperator(StpAdminUtil.getLoginUser());
        groupClassificationService.editGroupClassify(dto);

        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = InformationDisclosurePriv.GroupClassificationDelete)
    @Log(title = "删除组配分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{groupId}")
    public R<?> deleteGroupClassificaTion(@PathVariable("groupId") @LongId Long groupId) {

        groupClassificationService.removeById(groupId);

        return R.ok();
    }

}
