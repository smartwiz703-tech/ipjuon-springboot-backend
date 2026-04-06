package com.apthome.mapper;

import com.apthome.entity.AgreementSignature;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface AgreementMapper {

    @Select("""
        SELECT ag.*, r.name AS resident_name, r.building_code, r.unit_number,
               n.title AS notice_title
        FROM agreement_signatures ag
        JOIN residents r ON ag.resident_id = r.id
        LEFT JOIN notices n ON ag.notice_id = n.id
        WHERE r.unit_id IN (SELECT id FROM units WHERE site_id = #{siteId})
        ORDER BY ag.signed_at DESC
        """)
    List<AgreementSignature> selectBySiteId(@Param("siteId") String siteId);

    @Select("SELECT * FROM agreement_signatures WHERE id = #{id}")
    Optional<AgreementSignature> selectById(String id);

    @Select("SELECT * FROM agreement_signatures WHERE resident_id = #{residentId}")
    List<AgreementSignature> selectByResidentId(String residentId);

    @Select("""
        SELECT COUNT(*) FROM agreement_signatures
        WHERE notice_id = #{noticeId} AND resident_id = #{residentId}
        """)
    int selectCountByNoticeAndResident(@Param("noticeId") String noticeId,
                                       @Param("residentId") String residentId);

    @Insert("""
        INSERT INTO agreement_signatures (id, resident_id, notice_id, signature_data, agreed, created_by, signed_at)
        VALUES (#{id}, #{residentId}, #{noticeId}, #{signatureData}, #{agreed}, #{createdBy}, NOW())
        ON DUPLICATE KEY UPDATE agreed=#{agreed}, signature_data=#{signatureData}, signed_at=NOW()
        """)
    void insertOrUpdate(AgreementSignature sig);
}
