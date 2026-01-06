package org.example.work_demo.entity;

import jakarta.persistence.*;
import java.util.Date;
/**
 * @Date 1/6/2026  12:29 PM
 * @Version 1.0
 */
@Entity
public class LeaveApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String studentName;
    private Integer days;
    private String status; // 状态：审批中、已通过、已拒绝
    private Date applyTime;

    // 必须有无参构造
    public LeaveApplication() {}

    public LeaveApplication(String studentName, Integer days) {
        this.studentName = studentName;
        this.days = days;
        this.status = "审批中";
        this.applyTime = new Date();
    }

    // Getters and Setters (省略以节省篇幅，实际写代码请补全)
    public Long getId() { return id; }
    public String getStudentName() { return studentName; }
    public Integer getDays() { return days; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getApplyTime() { return applyTime; }
}
