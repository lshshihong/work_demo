package org.example.work_demo.controller;


import org.example.work_demo.entity.LeaveApplication;
import org.example.work_demo.repository.LeaveRepository;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * @Date 1/6/2026  12:13 PM
 * @Version 1.0
 */
@Controller
public class LeaveController {
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final LeaveRepository leaveRepository; // 注入仓库

    public LeaveController(RuntimeService runtimeService, TaskService taskService, LeaveRepository leaveRepository) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.leaveRepository = leaveRepository;
    }

    // 1. 首页 / 申请页
    @GetMapping("/")
    public String index(Model model) {
        // 从 H2 数据库获取所有历史申请
        List<LeaveApplication> historyList = leaveRepository.findAllByOrderByApplyTimeDesc();
        model.addAttribute("historyList", historyList);

        // 计算一些简单的统计数据
        long total = historyList.size();
        long pending = historyList.stream().filter(a -> "审批中".equals(a.getStatus())).count();
        model.addAttribute("totalApp", total);
        model.addAttribute("pendingApp", pending);

        return "index";
    }

    // 提交请假申请
    @PostMapping("/apply")
    public String apply(@RequestParam String studentName, @RequestParam int days) {
        // A. 先保存业务数据到 H2
        LeaveApplication app = new LeaveApplication(studentName, days);
        leaveRepository.save(app);

        // B. 再启动流程
        Map<String, Object> variables = new HashMap<>();
        variables.put("studentName", studentName);
        variables.put("days", days);
        variables.put("businessKey", app.getId()); // 将业务ID存入流程，方便关联

        runtimeService.startProcessInstanceByKey("leaveProcess", app.getId().toString(), variables);

        return "redirect:/"; // 提交后刷新首页，就能看到新数据了
    }

    // 2. 待办任务列表页 (模拟经理登录查看)
    @GetMapping("/tasks")
    public String taskList(Model model) {
        // 查询所有名为 "Manager Approval" 的任务
        List<Task> tasks = taskService.createTaskQuery()
                .taskName("Manager Approval")
                .includeProcessVariables()
                .orderByTaskCreateTime().desc() // 按时间倒序，新的在上面
                .list();

        model.addAttribute("tasks", tasks);
        return "task-list";
    }

    // 3. 审批处理页
    @GetMapping("/approve/{taskId}")
    public String showApprovePage(@PathVariable String taskId, Model model) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        // 获取流程中的变量 (例如是谁请假，请了几天)
        Map<String, Object> variables = taskService.getVariables(taskId);
        model.addAttribute("task", task);
        model.addAttribute("vars", variables);
        return "approve-detail";
    }

    // 执行审批操作
    @PostMapping("/approve/{taskId}")
    public String completeTask(@PathVariable String taskId, @RequestParam Boolean approved) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        // 获取关联的业务ID
        ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();
        String businessKey = pi.getBusinessKey();

        // 更新 H2 数据库中的状态
        if (businessKey != null) {
            LeaveApplication app = leaveRepository.findById(Long.parseLong(businessKey)).orElse(null);
            if (app != null) {
                app.setStatus(approved ? "已通过" : "已拒绝");
                leaveRepository.save(app);
            }
        }

        // 完成工作流任务
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        taskService.complete(taskId, variables);
        return "redirect:/tasks";
    }
}
