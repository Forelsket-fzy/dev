package org.fangzy.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.fangzy.pojo.Role;
import org.fangzy.pojo.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;


/**
* @author f1805
* @description 针对表【user(用户表)】的数据库操作Mapper
* @createDate 2026-02-09 15:40:20
* @Entity org.fangzy.pojo.User
*/

@Mapper
public interface UserMapper extends BaseMapper<User> {

    //根据用户id查询角色
    @Select("""
            SELECT r.*
            FROM user_role ur
            INNER JOIN role r ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
            """)
    List<Role> findRolesByUserId(@Param("userId") Integer userId);

    //根据用户id查询权限
    @Select("""
            SELECT DISTINCT p.permission_code
            FROM user_role ur
            INNER JOIN role_permission rp ON rp.role_id = ur.role_id
            INNER JOIN permission p ON p.id = rp.permission_id
            WHERE ur.user_id = #{userId}
            """)
    List<String> findPermissionCodesByUserId(@Param("userId") Integer userId);

    @Select("SELECT email FROM user WHERE email=#{email}")
    String existsByEmail(@Param("email") String email);


}




