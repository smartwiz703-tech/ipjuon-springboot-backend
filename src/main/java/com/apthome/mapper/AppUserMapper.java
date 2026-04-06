package com.apthome.mapper;

import com.apthome.entity.AppUser;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface AppUserMapper {

    @Select("SELECT * FROM app_users WHERE email = #{email}")
    Optional<AppUser> selectByEmail(String email);

    @Select("SELECT * FROM app_users WHERE id = #{id}")
    Optional<AppUser> selectById(String id);

    @Select("SELECT role FROM user_roles WHERE user_id = #{userId}")
    List<String> selectRolesByUserId(String userId);

    @Insert("INSERT INTO app_users (id, email, password_hash, name, phone, site_id, is_active, created_by, created_at) " +
            "VALUES (#{id}, #{email}, #{passwordHash}, #{name}, #{phone}, #{siteId}, #{isActive}, #{createdBy}, NOW())")
    void insert(AppUser user);

    @Insert("INSERT INTO user_roles (user_id, role, created_by) VALUES (#{userId}, #{role}, #{createdBy})")
    void insertRole(@Param("userId") String userId, @Param("role") String role, @Param("createdBy") String createdBy);

    @Update("UPDATE app_users SET last_login_at = NOW() WHERE id = #{id}")
    void updateLastLogin(String id);

    @Update("UPDATE app_users SET is_active = #{isActive}, updated_by = #{updatedBy} WHERE id = #{id}")
    void updateActive(@Param("id") String id, @Param("isActive") boolean isActive, @Param("updatedBy") String updatedBy);
}

    // 아래 메서드 추
    @Select("SELECT * FROM app_users ORDER BY created_at DESC")
    List<AppUser> selectAll();

    @Update("UPDATE app_users SET password_hash = #{passwordHash}, updated_by = #{updatedBy} WHERE id = #{id}")
    void updatePassword(@Param("id") String id, @Param("passwordHash") String passwordHash, @Param("updatedBy") String updatedBy);

}