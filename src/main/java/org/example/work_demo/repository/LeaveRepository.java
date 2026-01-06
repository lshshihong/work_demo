package org.example.work_demo.repository;


import org.example.work_demo.entity.LeaveApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 * @Date 1/6/2026  12:30 PM
 * @Version 1.0
 */
public interface LeaveRepository extends JpaRepository<LeaveApplication, Long> {
    // 自动生成查询：按申请时间倒序排列 (最新的在前面)
    List<LeaveApplication> findAllByOrderByApplyTimeDesc();
}