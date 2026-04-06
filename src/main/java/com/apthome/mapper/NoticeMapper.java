package com.apthome.mapper;

import com.apthome.entity.Notice;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface NoticeMapper {

    // Dynamic SQL defined in NoticeMapper.xml
    List<Notice> selectPublished(@Param("siteId") String siteId,
                                 @Param("type") String type,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    @Select("SELECT * FROM notices WHERE site_id = #{siteId} ORDER BY created_at DESC LIMIT #{offset}, #{limit}")
    List<Notice> selectAllBySiteId(@Param("siteId") String siteId,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    @Select("SELECT * FROM notices WHERE id = #{id}")
    Optional<Notice> selectById(String id);

    @Insert("INSERT INTO notices (id, site_id, author_id, title, content, type, is_pinned, is_published, image_url, published_at, created_by, created_at, updated_at) " +
            "VALUES (#{id}, #{siteId}, #{authorId}, #{title}, #{content}, #{type}, #{isPinned}, #{isPublished}, #{imageUrl}, #{publishedAt}, #{createdBy}, NOW(), NOW())")
    void insert(Notice notice);

    @Update("UPDATE notices SET title=#{title}, content=#{content}, type=#{type}, is_pinned=#{isPinned}, " +
            "is_published=#{isPublished}, image_url=#{imageUrl}, published_at=#{publishedAt}, " +
            "updated_by=#{updatedBy}, updated_at=NOW() WHERE id=#{id}")
    void update(Notice notice);

    @Delete("DELETE FROM notices WHERE id = #{id}")
    void deleteById(String id);
}
