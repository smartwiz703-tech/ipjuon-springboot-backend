package com.apthome.mapper;

import com.apthome.entity.MovingSchedule;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface MovingScheduleMapper {

    @Select("SELECT * FROM moving_schedules WHERE site_id = #{siteId} AND move_in_date = #{date} ORDER BY time_slot ASC")
    List<MovingSchedule> selectBySiteIdAndDate(@Param("siteId") String siteId, @Param("date") LocalDate date);

    @Select("SELECT * FROM moving_schedules WHERE site_id = #{siteId} ORDER BY move_in_date DESC, time_slot ASC LIMIT #{offset}, #{limit}")
    List<MovingSchedule> selectBySiteId(@Param("siteId") String siteId,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);

    @Select("SELECT * FROM moving_schedules WHERE resident_id = #{residentId} ORDER BY created_at DESC LIMIT 1")
    Optional<MovingSchedule> selectByResidentId(String residentId);

    @Select("SELECT * FROM moving_schedules WHERE id = #{id}")
    Optional<MovingSchedule> selectById(String id);

    @Insert("INSERT INTO moving_schedules (id, resident_id, site_id, building_code, unit_number, resident_name, resident_phone, " +
            "move_in_date, time_slot, vehicle_type, status, created_by, created_at) " +
            "VALUES (#{id}, #{residentId}, #{siteId}, #{buildingCode}, #{unitNumber}, #{residentName}, #{residentPhone}, " +
            "#{moveInDate}, #{timeSlot}, #{vehicleType}, #{status}, #{createdBy}, NOW())")
    void insert(MovingSchedule schedule);

    @Update("UPDATE moving_schedules SET status=#{status}, admin_memo=#{adminMemo}, updated_by=#{updatedBy} WHERE id=#{id}")
    void update(MovingSchedule schedule);
}
