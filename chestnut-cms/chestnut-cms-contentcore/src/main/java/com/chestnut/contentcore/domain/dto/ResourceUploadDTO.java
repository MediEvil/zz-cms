package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsSite;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Builder
public class ResourceUploadDTO extends BaseDTO {
    private Long resourceId;
	private CmsSite site;

	private MultipartFile file;
	
	private String name;
	
	private String remark;

	private String classPath;
    /**
     * 资源类型ID
     */
    private Long resourceClassificationId;
	
}
