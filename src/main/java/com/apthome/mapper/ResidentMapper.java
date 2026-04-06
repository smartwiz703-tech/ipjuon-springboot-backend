package com.apthome.mapper;

import com.apthome.entity.Resident;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ResidentMapper {

    // Dynamic SQL defined in ResidentMapper.xml
    List<Resident> selectBySiteId(@Param("siteId") String siteId,
                                  @Param("keyword") String keyword,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    @Select("SELECT * FROM residents WHERE id = #{id}")
    Optional<Resident> selectById(String id);

    @Select("SELECT * FROM residents WHERE phone = #{phone}")
    Optional<Resident> selectByPhone(String phone);

    @Insert("INSERT INTO residents (id, site_id, unit_id, name, phone, building_code, unit_number, unit_type, " +
            "move_in_date, status, notify_notice, notify_payment, notify_defect, notify_event, notify_move_in, created_by, created_at) " +
            "VALUES (#{id}, #{siteId}, #{unitId}, #{name}, #{phone}, #{buildingCode}, #{unitNumber}, #{unitType}, " +
            "#{moveInDate}, #{status}, #{notifyNotice}, #{notifyPayment}, #{notifyDefect}, #{notifyEvent}, #{notifyMoveIn}, #{createdBy}, NOW())")
    void insert(Resident resident);

    @Update("UPDATE residents SET name=#{name}, phone=#{phone}, building_code=#{buildingCode}, unit_number=#{unitNumber}, " +
            "unit_type=#{unitType}, move_in_date=#{moveInDate}, status=#{status}, " +
            "notify_notice=#{notifyNotice}, notify_payment=#{notifyPayment}, notify_defect=#{notifyDefect}, " +
            "notify_event=#{notifyEvent}, notify_move_in=#{notifyMoveIn}, updated_by=#{updatedBy} WHERE id=#{id}")
    void update(Resident resident);

    @Delete("DELETE FROM residents WHERE id = #{id}")
    void deleteById(String id);

    @Select("SELECT * FROM residents WHERE unit_id = #{unitId} LIMIT 1")
    Optional<com.apthome.entity.Resident> selectByUnitId(String unitId);

}