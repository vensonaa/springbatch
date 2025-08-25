package com.example.controller;

import com.example.model.User;
import com.example.repository.UserRepository;
import com.example.service.BatchJobService;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
@CrossOrigin(origins = "*")
public class BatchController {

    @Autowired
    private BatchJobService batchJobService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startJob(@RequestParam("jobName") String jobName) {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            
            JobExecution jobExecution = batchJobService.startJob(jobName, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("executionId", jobExecution.getId());
            response.put("status", jobExecution.getStatus());
            response.put("message", "Job started successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/upload-and-process")
    public ResponseEntity<Map<String, Object>> uploadAndProcessFile(@RequestParam("file") MultipartFile file) {
        try {
            // Save uploaded file
            String uploadDir = "uploads";
            Files.createDirectories(Paths.get(uploadDir));
            
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.copy(file.getInputStream(), filePath);
            
            // Start batch job with file parameter
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .addString("inputFile", filePath.toString())
                    .toJobParameters();
            
            JobExecution jobExecution = batchJobService.startJob("importUserJob", jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("executionId", jobExecution.getId());
            response.put("status", jobExecution.getStatus());
            response.put("fileName", fileName);
            response.put("message", "File uploaded and job started successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/status/{executionId}")
    public ResponseEntity<Map<String, Object>> getJobStatus(@PathVariable Long executionId) {
        try {
            Map<String, Object> jobSummary = batchJobService.getJobExecutionSummary(executionId);
            if (jobSummary != null) {
                return ResponseEntity.ok(jobSummary);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobExecution>> getJobExecutions(@RequestParam(defaultValue = "importUserJob") String jobName) {
        try {
            List<JobExecution> executions = batchJobService.getJobExecutions(jobName);
            return ResponseEntity.ok(executions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/stop/{executionId}")
    public ResponseEntity<Map<String, Object>> stopJob(@PathVariable Long executionId) {
        try {
            boolean stopped = batchJobService.stopJob(executionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", stopped);
            response.put("message", stopped ? "Job stopped successfully" : "Job could not be stopped");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        try {
            List<User> users = userRepository.findAll();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", userRepository.count());
            stats.put("departments", userRepository.findAll().stream()
                    .map(User::getDepartment)
                    .distinct()
                    .count());
            stats.put("averageSalary", userRepository.findAll().stream()
                    .mapToDouble(User::getSalary)
                    .average()
                    .orElse(0.0));
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
