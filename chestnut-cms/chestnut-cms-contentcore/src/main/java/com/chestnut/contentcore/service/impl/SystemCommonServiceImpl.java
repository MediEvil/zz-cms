package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.domain.CmsSystemCommon;
import com.chestnut.contentcore.mapper.CmsSystemCommonMapper;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.service.ISystemCommonService;

import com.chestnut.contentcore.service.InformationDisclosureNodeService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SystemCommonServiceImpl extends ServiceImpl<CmsSystemCommonMapper, CmsSystemCommon> implements ISystemCommonService {

    @Lazy
    @Resource
    private InformationDisclosureNodeService nodeService;

    //信息公开键前缀
    private static final String DISCLOSURE_PREFIX = "disclosure:node";

    //信息公开索引号初始值
    private static final String INITIAL_VALUE = "00001";
    @Override
    public Boolean saveDisclosureSiteValue(Long nodeId , LoginUser user) {
        CmsSystemCommon systemCommon = new CmsSystemCommon();
        systemCommon.setId(IdUtils.getSnowflakeId());
        systemCommon.setCommonKey(DISCLOSURE_PREFIX + ":" + nodeId.toString());
        systemCommon.setValue(INITIAL_VALUE);
        systemCommon.setCreateTime(LocalDateTime.now());
        systemCommon.setCreateBy(user.getUsername());
        return save(systemCommon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String buildPublicIndex(Long nodeId, LoginUser user) {

        //获取站点识别码
        String areaCode = nodeService.getById(nodeId).getAreaCode();

        //获取当前站点的nextValue
        LambdaQueryWrapper<CmsSystemCommon> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsSystemCommon::getCommonKey,DISCLOSURE_PREFIX + ":" + nodeId);
        CmsSystemCommon systemCommon = getOne(cq);
        String value = systemCommon.getValue();

        //生成公开索引码
        String publicIndex = areaCode + "/" + LocalDateTime.now().getYear() + "-" + value;

        if (value.equals("99999") ){
            throw new RuntimeException("索引号达到上限");
        }
        //更新nextValue
        systemCommon.setValue(autoGenericCode(value,5));
        systemCommon.setUpdateBy(user.getUsername());
        systemCommon.setUpdateTime(LocalDateTime.now());
        updateById(systemCommon);

        return publicIndex;
    }


    private String autoGenericCode(String code, int num) {
        String result = "";
        // 保留num的位数
        // 0 代表前面补充0
        // num 代表长度为4
        // d 代表参数为正数型
        result = String.format("%0" + num + "d", Integer.parseInt(code) + 1);
        return result;
    }

    /**
     * 每年1月1日0点15分重新计算信息公开的nextValue
     */
    @Async
    @Scheduled(cron="0 15 0 1 1 ?")
    @Transactional(rollbackFor = Exception.class)
    public void resetSiteNextValue(){
        log.info("站点索引号清零定时任务开始");
        LambdaQueryWrapper<CmsSystemCommon> cq = new LambdaQueryWrapper<>();
        cq.like(CmsSystemCommon::getCommonKey,DISCLOSURE_PREFIX);
        List<CmsSystemCommon> systemCommonList = list(cq);
        if (!systemCommonList.isEmpty()){
            systemCommonList.forEach(cmsSystemCommon -> {
                cmsSystemCommon.setValue(INITIAL_VALUE);
                cmsSystemCommon.setUpdateTime(LocalDateTime.now());
            });
            updateBatchById(systemCommonList);
        }
        log.info("站点索引号清零定时任务结束");
    }



}
