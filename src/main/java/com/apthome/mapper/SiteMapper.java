package com.apthome.mapper;

import com.apthome.entity.Site;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface SiteMapper {

    @Select("SELECT * FROM sites ORDER BY created_at DESC")
    List<Site> selectAll();

    @Select("SELECT * FROM sites WHERE id = #{id}")
    Optional<Site> selectById(String id);

    @Insert("INSERT INTO sites (id, name, address, total_units, building_count, move_in_start, move_in_end, status, created_by, created_at) " +
            "VALUES (#{id}, #{name}, #{address}, #{totalUnits}, #{buildingCount}, #{moveInStart}, #{moveInEnd}, #{status}, #{createdBy}, NOW())")
    void insert(Site site);

    @Update("UPDATE sites SET name=#{name}, address=#{address}, total_units=#{totalUnits}, " +
            "building_count=#{buildingCount}, move_in_start=#{moveInStart}, move_in_end=#{moveInEnd}, " +
            "status=#{status}, updated_by=#{updatedBy} WHERE id=#{id}")
    void update(Site site);
}
