package com.chestnut.contentcore.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsCopyAuth;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.SynchronousAddDTO;
import com.chestnut.contentcore.enums.ShareAndAcceptType;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.enums.SynchronousModeType;
import com.chestnut.contentcore.mapper.CmsCatalogMapper;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsCopyAuthService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.system.security.StpAdminUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import com.chestnut.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.contentcore.domain.CmsSynchronous;
import com.chestnut.contentcore.service.ICmsSynchronousService;

/**
 * 栏目同步关系Controller
 * 
 * @author chestnut
 * @date 2023-11-17
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/contentcore/synchronous")
public class CmsSynchronousController extends BaseRestController
{
    @Autowired
    private ICmsSynchronousService cmsSynchronousService;
    /**
     * 新增栏目同步关系
     */
    @Log(title = "新增栏目同步关系", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> add(@RequestBody SynchronousAddDTO synchronousAddDTO) {
        // 获取传入参数
        List<Long> catalogIds = synchronousAddDTO.getCatalogIds();  // 获取目标栏目ID列表
        Long sourceCatalogId = synchronousAddDTO.getSourceCatalogId();  // 获取源栏目ID
        String synchronousType = synchronousAddDTO.getSynchronousType();  // 获取同步类型
        String synchronousMode = synchronousAddDTO.getSynchronousMode();  // 获取同步模式
        String message = cmsSynchronousService.addSynchronizationAttribute(catalogIds, sourceCatalogId, synchronousType, synchronousMode);
        if(!message.equals(Status.ENABLE.getValue())){
            return R.fail(message);
        }
        return R.ok();
    }


    /**
     * 删除栏目同步关系
     */
    @Log(title = "栏目同步关系", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public R<?> remove(@PathVariable Long[] ids)
    {
        Optional.ofNullable(ids) // 使用 Optional.ofNullable() 处理可能为空的情况
                .map(Arrays::asList) // 将数组转换为 List
                .map(list -> cmsSynchronousService.listByIds(list)) // 调用服务获取数据
                .filter(cmsSynchronous -> !cmsSynchronous.isEmpty()) // 过滤空列表
                .ifPresent(cmsSynchronous -> {
                    cmsSynchronous.forEach(synchronous -> synchronous.setEnabledFlag(Status.DISABLE.getValue())); // 针对列表中的每个元素执行操作
                    cmsSynchronousService.updateBatchById(cmsSynchronous); // 批量更新数据
                });

        return R.ok(); // 返回成功状态
    }
}
