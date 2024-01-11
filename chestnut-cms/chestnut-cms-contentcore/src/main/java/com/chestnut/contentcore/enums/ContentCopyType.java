package com.chestnut.contentcore.enums;

import java.util.Objects;

/**
 * 内容复制方式
 *
 */
public class ContentCopyType {
	/**
	 * 默认实体无复制单独本体
	 */
	public static final int Entity = 0;

	/**
	 * 独立复制，完整拷贝内容所有信息，拷贝的内容变更与源内容无关，仅仅记录来源
	 */
	public static final int Independency = 1;
	
	/**
	 * 映射，仅拷贝基础内容信息，可独立修改基础信息，也就是CmsContent表的数据可独立修改，内容详情也就是扩展表共享自来源不可修改
	 */
	public static final int Mapping = 2;
	/**
	 * 引用，完整拷贝内容所有信息，拷贝的内容变更跟随源内容，内容不可更改 发布时在本站发布
	 */
	public static final int Quote = 3;
	/**
	 * 链接，仅拷贝标题，拷贝的标题变更跟随源内容，不可更改 发布时引用本体链接
	 */
	public static final int Linkd = 4;
	/**
	 * 是否独立复制内容
	 *
	 * @param v
	 * @return
	 */
	public static boolean isEntity(Integer v) {
		return Objects.nonNull(v) && v.intValue() == Entity;
	}
	/**
	 * 是否独立复制内容
	 * 
	 * @param v
	 * @return
	 */
	public static boolean isIndependency(Integer v) {
		return Objects.nonNull(v) && v.intValue() == Independency;
	}
	
	/**
	 * 是否映射内容
	 *
	 * @param v
	 * @return
	 */
	public static boolean isMapping(Integer v) {
		return Objects.nonNull(v) && v.intValue() == Mapping;
	}
	/**
	 * 是否引用内容
	 *
	 * @param v
	 * @return
	 */
	public static boolean IsQuote(Integer v) {
		return Objects.nonNull(v) && v.intValue() == Quote;
	}
	/**
	 * 是否链接内容
	 *
	 * @param v
	 * @return
	 */
	public static boolean IsLinkd(Integer v) {
		return Objects.nonNull(v) && v.intValue() == Linkd;
	}

	/**
	 * 引用类型
	 * @param v
	 * @return
	 */
	public static String IsType(Integer v) {
		if(isIndependency(v)){
			return "实体";
		}
		if(IsQuote(v)){
			return "引用";
		}
		if(IsLinkd(v)){
			return "链接";
		}
		return "";
	}
}
