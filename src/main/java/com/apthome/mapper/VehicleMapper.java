package com.apthome.mapper;

import com.apthome.entity.Vehicle;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface VehicleMapper {

    @Select("""
        SELECT v.*, r.name AS resident_name,
               r.building_code, r.unit_number
        FROM vehicles v
        JOIN residents r ON v.resident_id = r.id
        WHERE r.unit_id IN (SELECT id FROM units WHERE site_id = #{siteId})
        ORDER BY v.created_at DESC
        LIMIT #{limit} OFFSET #{offset}
        """)
    List<Vehicle> selectBySiteId(@Param("siteId") String siteId,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    @Select("SELECT * FROM vehicles WHERE id = #{id}")
    Optional<Vehicle> selectById(String id);

    @Select("SELECT * FROM vehicles WHERE resident_id = #{residentId}")
    List<Vehicle> selectByResidentId(String residentId);

    @Insert("""
        INSERT INTO vehicles (id, resident_id, license_plate, model, qr_status, created_by, created_at)
        VALUES (#{id}, #{residentId}, #{licensePlate}, #{model}, #{qrStatus}, #{createdBy}, NOW())
        """)
    void insert(Vehicle vehicle);

    @Update("""
        UPDATE vehicles SET license_plate=#{licensePlate}, model=#{model},
        qr_status=#{qrStatus}, qr_expiry=#{qrExpiry}, qr_code=#{qrCode},
        updated_by=#{updatedBy}, updated_at=NOW()
        WHERE id=#{id}
        """)
    void update(Vehicle vehicle);

    @Delete("DELETE FROM vehicles WHERE id = #{id}")
    void deleteById(String id);
}
