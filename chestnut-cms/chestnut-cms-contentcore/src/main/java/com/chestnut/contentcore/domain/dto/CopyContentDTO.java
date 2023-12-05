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
	@NotNull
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
	 * 目标栏目IDs
	 */
	@NotEmpty
	public List<Long> catalogIds;
}
