package com.apthome.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface NoticeReadMapper {

    @Select("SELECT COUNT(*) FROM notice_reads WHERE notice_id = #{noticeId} AND resident_id = #{residentId}")
    int selectCountByNoticeAndResident(@Param("noticeId") String noticeId, @Param("residentId") String residentId);

    @Insert("INSERT IGNORE INTO notice_reads (notice_id, resident_id, created_by, read_at) VALUES (#{noticeId}, #{residentId}, #{residentId}, NOW())")
    void insertRead(@Param("noticeId") String noticeId, @Param("residentId") String residentId);
}
