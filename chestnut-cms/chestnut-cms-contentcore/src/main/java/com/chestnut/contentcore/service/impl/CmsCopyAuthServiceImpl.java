package com.chestnut.contentcore.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.mapper.CmsCatalogMapper;
import com.chestnut.contentcore.mapper.CmsSiteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.chestnut.contentcore.mapper.CmsCopyAuthMapper;
import com.chestnut.contentcore.domain.CmsCopyAuth;
import com.chestnut.contentcore.service.ICmsCopyAuthService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 记录共享和接受站点Service业务层处理
 * 
 * @author chestnut
 * @date 2023-11-17
 */
@Service
@RequiredArgsConstructor
public class CmsCopyAuthServiceImpl extends ServiceImpl<CmsCopyAuthMapper, CmsCopyAuth> implements ICmsCopyAuthService
{

    private final CmsCopyAuthMapper cmsCopyAuthMapper;

    private final CmsSiteMapper cmsSiteMapper;
    private final CmsCatalogMapper catalogMapper;

    /**
     * 查询记录共享和接受站点
     * 
     * @param id 记录共享和接受站点主键
     * @return 记录共享和接受站点
     */
    @Override
    public CmsCopyAuth selectCmsCopyAuthById(Long id)
    {
        return cmsCopyAuthMapper.selectCmsCopyAuthById(id);
    }

    /**
     * 查询记录共享和接受站点列表
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 记录共享和接受站点
     */
    @Override
    public List<CmsCopyAuth> selectCmsCopyAuthList(CmsCopyAuth cmsCopyAuth)
    {
        return cmsCopyAuthMapper.selectCmsCopyAuthList(cmsCopyAuth);
    }

    /**
     * 新增记录共享和接受站点
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 结果
     */
    @Transactional
    @Override
    public int resettingCmsCopyAuth(CmsCopyAuth cmsCopyAuth, Long[] ids)
    {
        //返回受影响的结果行数
        int result = 0;
       //先把之前添加的都置为禁用状态
        List<CmsCopyAuth> cmsCopyAuthsList = this.lambdaQuery().eq(CmsCopyAuth::getSourceCatalogId, cmsCopyAuth.getSourceCatalogId())
                .eq(CmsCopyAuth::getShareAndAcceptType, cmsCopyAuth.getShareAndAcceptType())
                .list();
        // 构建要更新的实体列表
        if(!cmsCopyAuthsList.isEmpty()){
            for (CmsCopyAuth copyAuth : cmsCopyAuthsList) {
                copyAuth.setEnabledFlag(Status.DISABLE.getValue());
            }
            //批量更新
            this.updateBatchById(cmsCopyAuthsList);
        }
        //然后再新增现在的
        if(ids !=null && ids.length!=0){
            for (Long id : ids) {
                cmsCopyAuth.setTargetSiteId(id);
                //先查询有没有该条信息
                List<CmsCopyAuth> cmsCopyAuths = this.lambdaQuery()
                        .eq(CmsCopyAuth::getSourceCatalogId, cmsCopyAuth.getSourceCatalogId())
                        .eq(CmsCopyAuth::getTargetSiteId, cmsCopyAuth.getTargetSiteId())
                        .eq(CmsCopyAuth::getShareAndAcceptType, cmsCopyAuth.getShareAndAcceptType())
                        .list();
                //判断是否有这条数据
                if(!cmsCopyAuths.isEmpty()){
                    CmsCopyAuth cmsCopyAuth1 = cmsCopyAuths.get(0);
                    //如果有这条数据就修改这条数据的状态并添加上修改人和修改时间然后退出方法
                    cmsCopyAuth1.setEnabledFlag("0");
                    cmsCopyAuth1.setUpdateBy(cmsCopyAuth.getUpdateBy());
                    cmsCopyAuth1.setUpdateTime(LocalDateTime.now());
                    cmsCopyAuthMapper.updateCmsCopyAuth(cmsCopyAuth1);
                    result++;
                    continue;
                }
                //先查询出本站点的信息和栏目信息
                CmsCatalog sourceCmsCatalog = catalogMapper.selectById(cmsCopyAuth.getSourceCatalogId());
                CmsSite sourceCmsSite = cmsSiteMapper.selectById(sourceCmsCatalog.getSiteId());
                //目标站点信息
                CmsSite cmsSite = cmsSiteMapper.selectById(cmsCopyAuth.getTargetSiteId());
                cmsCopyAuth.setSourceSiteId(sourceCmsSite.getSiteId());
                cmsCopyAuth.setSourceSiteName(sourceCmsSite.getName());
                cmsCopyAuth.setSourceCatalogName(sourceCmsCatalog.getName());
                cmsCopyAuth.setTargetSiteName(cmsSite.getName());
                cmsCopyAuth.setEnabledFlag(Status.ENABLE.getValue());
                cmsCopyAuth.setCreateTime(LocalDateTime.now());
                cmsCopyAuth.setUpdateTime(LocalDateTime.now());
                cmsCopyAuthMapper.insertCmsCopyAuth(cmsCopyAuth);
                result++;
            }
            }


       return result;
    }

    /**
     * 修改记录共享和接受站点
     * 
     * @param cmsCopyAuth 记录共享和接受站点
     * @return 结果
     */
    @Override
    public int updateCmsCopyAuth(CmsCopyAuth cmsCopyAuth)
    {
        cmsCopyAuth.setUpdateTime(LocalDateTime.now());
        return cmsCopyAuthMapper.updateCmsCopyAuth(cmsCopyAuth);
    }

    /**
     * 批量删除记录共享和接受站点
     * 
     * @param ids 需要删除的记录共享和接受站点主键
     * @return 结果
     */
    @Override
    public int deleteCmsCopyAuthByIds(Long[] ids)
    {
        return cmsCopyAuthMapper.deleteCmsCopyAuthByIds(ids);
    }

    /**
     * 删除记录共享和接受站点信息
     * 
     * @param id 记录共享和接受站点主键
     * @return 结果
     */
    @Override
    public int deleteCmsCopyAuthById(Long id)
    {
        return cmsCopyAuthMapper.deleteCmsCopyAuthById(id);
    }
}
