package com.chestnut.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.domain.SysUserRole;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色表 数据层
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

	/**
	 * 根据用户ID查询角色
	 * 
	 * @param userName 用户名
	 * @return 角色列表
	 */
	@Select("SELECT r.* FROM " + SysUserRole.TABLE_NAME + " ur LEFT JOIN " + SysRole.TABLE_NAME
			+ " r ON ur.role_id = r.role_id WHERE ur.user_id = #{userId}")
	public List<SysRole> selectRolesByUserId(Long userId);


    @Select("""
               		<script>
            			select su.user_id
            			from sys_user_role sur 
            			left join sys_role sr on sr.role_id = sur.role_id
            			left join sys_user su on su.user_id = sur.user_id
            			where sur.role_id = #{roleId}
            			<if test = 'deptId != null'>
                     and su.dept_id = #{deptId}
                      </if>
                      </script>
            """)
    List<Long> selectUsersByRoleId(@Param("roleId") Long roleId, @Param("deptId") Long deptId);
}
