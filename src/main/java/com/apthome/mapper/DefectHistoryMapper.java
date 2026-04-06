package com.apthome.mapper;

import com.apthome.entity.DefectHistory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DefectHistoryMapper {

    @Select("SELECT * FROM defect_histories WHERE defect_id = #{defectId} ORDER BY created_at ASC")
    List<DefectHistory> selectByDefectId(String defectId);

    @Insert("INSERT INTO defect_histories (id, defect_id, changed_by, from_status, to_status, comment, created_by, created_at) " +
            "VALUES (#{id}, #{defectId}, #{changedBy}, #{fromStatus}, #{toStatus}, #{comment}, #{createdBy}, NOW())")
    void insert(DefectHistory history);
}
