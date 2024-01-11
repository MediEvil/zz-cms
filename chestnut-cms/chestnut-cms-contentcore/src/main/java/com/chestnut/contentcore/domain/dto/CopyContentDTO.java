package com.chestnut.contentcore.domain.dto;

import java.util.List;

import com.chestnut.common.security.domain.BaseDTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CopyContentDTO extends BaseDTO {

	/**
	 * 复制类型<br/>
	 * 
	 * @see com.chestnut.contentcore.ContentCoreConsts
	 */
	public Integer copyType;
	/**
	 * 0 = 当前想要进行拉取
	 * 1 = 当前想要进行呈送
	 */


	public Long sourceCatalogId;

	public Long targetSiteId;
	/**
	 * 复制内容IDs
	 */
	public List<Long> contentIds;
	/**
	 * 目标站点IDs
	 */
	public List<Long> targetSiteIds;
	/**
	 * 当前站点ID
	 */
	public Long sourceSiteId;
	
	/**
	 * 目标栏目IDs
	 */
	public List<Long> catalogIds;
	/**
	 * 目标栏目IDs
	 */
	public List<CopyContentCatalogDTO> catalogIdList;
	/**
	 * 目标栏目IDs
	 */
	public List<Long> catalogId;
	/**
	 * 是否是同步属性添加
	 */
	public boolean isSynchronous;
}
