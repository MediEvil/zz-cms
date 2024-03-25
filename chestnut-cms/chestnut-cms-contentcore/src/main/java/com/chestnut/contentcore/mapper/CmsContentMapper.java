package com.chestnut.contentcore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.db.DBConstants;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.service.impl.SiteStatServiceImpl.SiteStatData;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface CmsContentMapper extends BaseMapper<CmsContent> {
	
	/**
	 * 按内容类型分组统计内容数量
	 * 
	 * @param siteId
	 * @return
	 */
	@Select("""
			<script>
			SELECT content_type dataKey, COUNT(*) dataValue FROM cms_content
			<if test=' siteId != null and siteId != 0 '> WHERE site_id = #{siteId}  </if>
			GROUP BY content_type
			</script>
			""")
	List<SiteStatData> countContentGroupByType(@Param("siteId") Long siteId);

	/**
	 * 查询指定条件的逻辑删除内容分页数据
	 *
	 * @param page
	 * @param siteId
	 * @param catalogId
	 * @param title
	 * @param beginTime
	 * @param endTime
	 * @return
	 */
	@Select("""
			<script>
			SELECT * FROM cms_content 
			WHERE site_id = #{siteId} 
			AND deleted = 1
			AND catalog_id = #{catalogId}
			<if test=' title != null and title != "" '>
				and title = #{title}
			</if>
			<if test = 'beginTime != null'>
			             and create_time &gt;= #{beginTime}
			        	</if>
			        	<if test = 'endTime != null'>
			             and create_time &lt;= #{endTime}
			        	</if>
			ORDER BY update_time DESC
			</script>
			""")
	Page<CmsContent> selectPageWithLogicDel(IPage<CmsContent> page, @Param("siteId") Long siteId,
											@Param("catalogId") Long catalogId,
											@Param("title") String title,
											@Param("beginTime") Date beginTime,
											@Param("endTime") Date endTime);

	@Select("""
			<script>
			SELECT * FROM cms_content 
			WHERE site_id = #{siteId} 
			AND deleted = 1
			AND catalog_id = #{catalogId}
			</script>
			""")
	List<CmsContent> selectWithLogicDel(@Param("siteId") Long siteId,
										@Param("catalogId") Long catalogId);


	/**
	 * 查询指定IDs的逻辑删除内容列表
	 *
	 * @param contentIds
	 * @return
	 */
	@Select("""
			<script>
			SELECT * FROM cms_content WHERE content_id in (
			<foreach item="contentId" collection="contentIds" separator=",">
			#{contentId}
			</foreach>
			)
			</script>
			""")
	List<CmsContent> selectByIdsWithLogicDel(@Param("contentIds") List<Long> contentIds);

	/**
	 * 获取指定备份时间之前的逻辑删除标识为1的数据总数
	 * 
	 * @param updateTime
	 * @return
	 */
	@Select("SELECT count(*) FROM cms_content WHERE deleted = " + DBConstants.DELETED_YES + " AND update_time < #{updateTime}")
	Long selectCountBeforeWithLogicDel(@Param("updateTime") LocalDateTime updateTime);
	
	/**
	 * 获取指定备份时间之前的内容逻辑删除标识为1的数据
	 * 
	 * @param page
	 * @param updateTime
	 * @return
	 */
	@Select("SELECT * FROM cms_content WHERE deleted = " + DBConstants.DELETED_YES + " AND update_time < #{updateTime}")
	Page<CmsContent> selectPageBeforeWithLogicDel(IPage<CmsContent> page, @Param("updateTime") LocalDateTime updateTime);

	/**
	 * 删除指定内容，忽略逻辑删除标识
	 *
	 * @param contentIds
	 * @return
	 */
	@Delete("""
			<script>
			DELETE FROM cms_content WHERE content_id in (
			<foreach item="contentId" collection="contentIds" separator=",">
			#{contentId}
			</foreach>
			)
			</script>
			""")
	Long deleteByIdsIgnoreLogicDel(@Param("contentIds") List<Long> contentIds);
	/**
	 * 物理删除内容
	 *
	 * @param backIds
	 * @return
	 */
	@Delete("""
			<script>
			DELETE FROM cms_content WHERE content_id in (
			<foreach item="contentId" collection="backIds" separator=",">
			#{contentId}
			</foreach>
			)
			</script>
			""")
	Long deleteContentsByIds(@Param("backIds") List<Long> backIds);

	@Delete("DELETE FROM cms_content WHERE content_id = #{contentId}")
	Long deleteByIdIgnoreLogicDel(@Param("contentId") Long contentId);

	/**
	 * 删除所有映射内容，忽略逻辑删除标识
	 *
	 * @param contentId
	 */
	@Delete("DELETE FROM cms_content WHERE copy_id = #{contentId} AND copy_type > " + ContentCopyType.Quote)
	Long deleteMappingIgnoreLogicDel(@Param("contentId") Long contentId);

	/**
	 * 删除站点内容，忽略逻辑删除标识影响
	 *
	 * @param siteId
	 * @param limit
	 * @return
	 */
	@Delete("DELETE FROM cms_content WHERE site_id = #{siteId} limit ${limit}")
	Long deleteBySiteIdIgnoreLogicDel(@Param("siteId") Long siteId, @Param("limit") Integer limit);

	/**
	 * 查询站点内容，忽略逻辑删除标识影响
	 * 
	 * @param siteId
	 * @return
	 */
	@Select("SELECT count(*) FROM cms_content WHERE site_id = #{siteId}")
	Long selectCountBySiteIdIgnoreLogicDel(@Param("siteId") Long siteId);

	/**
	 * 设置cms_content的逻辑删除标识为0
	 *
	 * @param contentId
	 * @return
	 */
	@Update("UPDATE cms_content SET deleted = " + DBConstants.DELETED_NO + " WHERE content_id = #{contentId}")
	Long recoverById(@Param("contentId") Long contentId);

	@Select("select * from cms_content where copy_id = #{contentId} and copy_type = 3")
	List<CmsContent> getQuoteContent(@Param("contentId") Long contentId);
}
