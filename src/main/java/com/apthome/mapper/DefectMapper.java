package com.apthome.mapper;

import com.apthome.entity.Defect;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Mapper
public interface DefectMapper {

    // Dynamic SQL defined in DefectMapper.xml
    List<Defect> selectBySiteId(@Param("siteId") String siteId,
                                @Param("status") String status,
                                @Param("offset") int offset,
                                @Param("limit") int limit);

    @Select("SELECT * FROM defects WHERE resident_id = #{residentId} ORDER BY created_at DESC")
    List<Defect> selectByResidentId(String residentId);

    @Select("SELECT * FROM defects WHERE id = #{id}")
    Optional<Defect> selectById(String id);

    @Select("SELECT * FROM defects WHERE site_id = #{siteId} AND is_urgent = true AND status != 'COMPLETED' ORDER BY created_at DESC")
    List<Defect> selectUrgentBySiteId(String siteId);

    @Select("SELECT status, COUNT(*) as cnt FROM defects WHERE site_id = #{siteId} GROUP BY status")
    List<Map<String, Object>> selectCountByStatusForSite(String siteId);

    @Insert("INSERT INTO defects (id, site_id, resident_id, building_code, unit_number, category, description, " +
            "location, is_urgent, status, image_urls, created_by, created_at) " +
            "VALUES (#{id}, #{siteId}, #{residentId}, #{buildingCode}, #{unitNumber}, #{category}, #{description}, " +
            "#{location}, #{isUrgent}, #{status}, #{imageUrls}, #{createdBy}, NOW())")
    void insert(Defect defect);

    @Update("UPDATE defects SET status=#{status}, assigned_to=#{assignedTo}, admin_memo=#{adminMemo}, " +
            "resolved_at=#{resolvedAt}, updated_by=#{updatedBy} WHERE id=#{id}")
    void update(Defect defect);
}
