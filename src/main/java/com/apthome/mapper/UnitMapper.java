package com.apthome.mapper;

import com.apthome.entity.Unit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface UnitMapper {

    // Dynamic SQL defined in UnitMapper.xml
    List<Unit> selectBySiteId(@Param("siteId") String siteId,
                              @Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    @Select("SELECT * FROM units WHERE id = #{id}")
    Optional<Unit> selectById(String id);

    @Select("SELECT * FROM units WHERE resident_id = #{residentId} LIMIT 1")
    Optional<Unit> selectByResidentId(String residentId);

    @Select("SELECT COUNT(*) FROM units WHERE site_id = #{siteId} AND status = #{status}")
    long selectCountBySiteIdAndStatus(@Param("siteId") String siteId, @Param("status") String status);

    @Update("UPDATE units SET status = #{status}, updated_by = #{updatedBy} WHERE id = #{id}")
    void updateStatus(@Param("id") String id, @Param("status") String status, @Param("updatedBy") String updatedBy);

    @Update("UPDATE units SET resident_id = #{residentId}, status = 'CONTRACTED', updated_by = #{updatedBy} WHERE id = #{id}")
    void assignResident(@Param("id") String id, @Param("residentId") String residentId, @Param("updatedBy") String updatedBy);

    @Select("""
        SELECT * FROM units
        WHERE site_id = #{siteId}
        AND building_code = #{buildingCode}
        AND unit_number = #{unitNumber}
        LIMIT 1
        """)
    Optional<com.apthome.entity.Unit> selectByBuildingAndNumber(
        @Param("siteId") String siteId,
        @Param("buildingCode") String buildingCode,
        @Param("unitNumber") String unitNumber);


    @Insert("""
        INSERT INTO units (id, site_id, building_code, unit_number, area, unit_type, status, created_by, created_at)
        VALUES (#{id}, #{siteId}, #{buildingCode}, #{unitNumber}, #{area}, #{unitType}, #{status}, #{createdBy}, NOW())
        """)
    void insert(com.apthome.entity.Unit unit);

}