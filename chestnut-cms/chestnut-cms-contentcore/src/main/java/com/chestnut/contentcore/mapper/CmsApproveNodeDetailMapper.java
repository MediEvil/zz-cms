package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author admin
 * @description 针对表【cms_approve_node_detail(审核节点关联站点或者栏目详情表)】的数据库操作Mapper
 * @createDate 2024-01-17 13:34:27
 * @Entity com.chestnut.contentcore.domain.CmsApproveNodeDetail
 */
public interface CmsApproveNodeDetailMapper extends BaseMapper<CmsApproveNodeDetail> {

    @Select("""
            select *
            from cms_approve_node_detail cand 
            left join cms_approve_node can on can.id = cand.node_id
            where can.approve_id = #{approveId}
            and can.node_level = #{nodeLevel}
            and cand.catalog_id = #{catalogId}
            """)
    List<CmsApproveNodeDetail> getCmsApproveNodeDeatil(@Param("approveId") Long approveId,
                                                       @Param("nodeLevel") Integer nodeLevel,
                                                       @Param("catalogId") Long catalogId);


}
