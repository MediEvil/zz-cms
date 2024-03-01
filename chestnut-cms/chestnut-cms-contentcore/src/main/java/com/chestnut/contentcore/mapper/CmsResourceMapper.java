package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.service.impl.SiteStatServiceImpl.SiteStatData;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CmsResourceMapper extends BaseMapper<CmsResource> {
    /**
     * 修改指定IDs的逻辑删除内容列表
     *
     * @param resourceIds
     * @return
     */
    @Update("""
            <script>
            UPDATE  cms_resource SET deleted = 0 WHERE resource_id in (
            <foreach item="resourceId" collection="resourceIds" separator=",">
            #{resourceId}
            </foreach>
            )
            </script>
            """)
    int updateByIdsWithLogicDel(@Param("resourceIds") List<Long> resourceIds);

    /**
     * 查询指定IDs的逻辑删除内容列表
     *
     * @param resourceIds
     * @return
     */
    @Select("""
            <script>
            SELECT * FROM cms_resource WHERE resource_id in (
            <foreach item="resourceId" collection="resourceIds" separator=",">
            #{resourceId}
            </foreach>
            )
            </script>
            """)
    List<CmsResource> selectByIdsWithLogicDel(@Param("resourceIds") List<Long> resourceIds);

    @Select("""
            <script>
            SELECT * FROM cms_resource WHERE resource_classification_id = #{resourceClassificationId} AND deleted = 1
            </script>
            """)
    List<CmsResource> selectDeletedList(@Param("resourceClassificationId") Long resourceClassificationId);

    /**
     * 查询指定条件的逻辑删除内容分页数据
     *
     * @param page
     * @return
     */
    @Select("""
            <script>
            SELECT * FROM cms_resource WHERE resource_classification_id = #{resourceClassificationId} AND deleted = 1
            ORDER BY update_time DESC
            </script>
            """)
    Page<CmsResource> selectPageWithLogicDel(IPage<CmsContent> page, @Param("resourceClassificationId") Long resourceClassificationId);


	/**
	 * 按资源类型分组统计数量
	 * 
	 * @param siteId
	 * @return
	 */
	@Select("""
			<script>
			SELECT resource_type dataKey, COUNT(*) dataValue FROM cms_resource
			<if test=' siteId != null and siteId != 0 '> WHERE site_id = #{siteId}  </if>
			GROUP BY resource_type
			</script>
			""")
	List<SiteStatData> countResourceGroupByType(@Param("siteId") Long siteId);

    /**
     * 删除指定内容，忽略逻辑删除标识
     *
     * @param
     * @return
     */
    @Delete("""
            <script>
            DELETE FROM cms_resource WHERE resource_id = #{resourceId}
            </script>
            """)
    Long deleteByIdsIgnoreLogicDel(@Param("resourceId") Long resourceId);
}
