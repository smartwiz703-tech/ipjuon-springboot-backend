package com.apthome.mapper;

import com.apthome.entity.Payment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PaymentMapper {

    @Select("SELECT * FROM payments WHERE resident_id = #{residentId} ORDER BY sort_order ASC")
    List<Payment> selectByResidentId(String residentId);

    @Select("SELECT * FROM payments WHERE id = #{id}")
    Optional<Payment> selectById(String id);

    @Select("SELECT COUNT(*) FROM payments p " +
            "JOIN residents r ON p.resident_id = r.id " +
            "WHERE r.site_id = #{siteId} AND p.status = 'PENDING'")
    long selectCountPendingBySiteId(String siteId);

    @Insert("INSERT INTO payments (id, resident_id, title, type, base_amount, extension_amount, option_amount, " +
            "misc_amount, percentage, due_date, status, sort_order, created_by, created_at) " +
            "VALUES (#{id}, #{residentId}, #{title}, #{type}, #{baseAmount}, #{extensionAmount}, #{optionAmount}, " +
            "#{miscAmount}, #{percentage}, #{dueDate}, #{status}, #{sortOrder}, #{createdBy}, NOW())")
    void insert(Payment payment);

    @Update("UPDATE payments SET status=#{status}, paid_date=#{paidDate}, confirmation_number=#{confirmationNumber}, " +
            "updated_by=#{updatedBy} WHERE id=#{id}")
    void updatePaymentStatus(Payment payment);
}
