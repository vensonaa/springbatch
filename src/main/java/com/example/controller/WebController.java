package com.example.controller;

import com.example.model.User;
import com.example.repository.UserRepository;
import com.example.service.BatchJobService;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
public class WebController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BatchJobService batchJobService;

    @GetMapping("/")
    public String dashboard(Model model) {
        try {
            List<User> users = userRepository.findAll();
            model.addAttribute("users", users);
            model.addAttribute("totalUsers", users.size());
            
            // Get recent job executions
            List<JobExecution> recentJobs = batchJobService.getRecentJobExecutions(5);
            model.addAttribute("recentJobs", recentJobs);
            
            // Get job statistics
            Map<String, Long> jobStats = batchJobService.getJobStatistics();
            model.addAttribute("activeJobs", jobStats.get("activeJobs"));
            model.addAttribute("completedJobs", jobStats.get("completedJobs"));
            model.addAttribute("failedJobs", jobStats.get("failedJobs"));
            
            return "dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "dashboard";
        }
    }

    @GetMapping("/jobs")
    public String jobs(Model model) {
        try {
            List<JobExecution> jobExecutions = batchJobService.getJobExecutions("importUserJob");
            model.addAttribute("jobExecutions", jobExecutions);
            return "jobs";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "jobs";
        }
    }

    @GetMapping("/users")
    public String users(Model model) {
        try {
            List<User> users = userRepository.findAll();
            model.addAttribute("users", users);
            return "users";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "users";
        }
    }
}
