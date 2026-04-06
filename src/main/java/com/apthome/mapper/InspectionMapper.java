package com.apthome.mapper;

import com.apthome.entity.Inspection;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface InspectionMapper {

    @Select("""
        SELECT i.*, r.name AS resident_name, r.building_code, r.unit_number, r.phone
        FROM inspections i
        JOIN residents r ON i.resident_id = r.id
        WHERE i.site_id = #{siteId}
        ORDER BY i.schedule_date ASC, i.time_slot ASC
        """)
    List<Inspection> selectBySiteId(@Param("siteId") String siteId);

    @Select("SELECT * FROM inspections WHERE id = #{id}")
    Optional<Inspection> selectById(String id);

    @Select("SELECT * FROM inspections WHERE resident_id = #{residentId}")
    Optional<Inspection> selectByResidentId(String residentId);

    @Insert("""
        INSERT INTO inspections (id, resident_id, site_id, schedule_date, time_slot, status, created_by, created_at)
        VALUES (#{id}, #{residentId}, #{siteId}, #{scheduleDate}, #{timeSlot}, #{status}, #{createdBy}, NOW())
        ON DUPLICATE KEY UPDATE schedule_date=#{scheduleDate}, time_slot=#{timeSlot}, status=#{status}, updated_by=#{updatedBy}, updated_at=NOW()
        """)
    void insertOrUpdate(Inspection inspection);

    @Update("""
        UPDATE inspections SET status=#{status}, checkin_time=#{checkinTime},
        memo=#{memo}, updated_by=#{updatedBy}, updated_at=NOW()
        WHERE id=#{id}
        """)
    void update(Inspection inspection);
}
