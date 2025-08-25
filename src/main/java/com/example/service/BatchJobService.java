package com.example.service;

import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BatchJobService {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobExplorer jobExplorer;

    @Autowired
    private Job importUserJob;

    public JobExecution startJob(String jobName, JobParameters jobParameters) throws Exception {
        Job job = getJobByName(jobName);
        return jobLauncher.run(job, jobParameters);
    }

    public JobExecution startJob(String jobName) throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();
        return startJob(jobName, jobParameters);
    }

    public List<JobExecution> getJobExecutions(String jobName) {
        List<JobInstance> jobInstances = jobExplorer.getJobInstances(jobName, 0, Integer.MAX_VALUE);
        return jobInstances.stream()
                .flatMap(instance -> jobExplorer.getJobExecutions(instance).stream())
                .collect(Collectors.toList());
    }

    public JobExecution getJobExecution(Long executionId) {
        return jobExplorer.getJobExecution(executionId);
    }

    public List<JobInstance> getJobInstances(String jobName, int start, int count) {
        return jobExplorer.getJobInstances(jobName, start, count);
    }

    public StepExecution getStepExecution(Long jobExecutionId, Long stepExecutionId) {
        return jobExplorer.getStepExecution(jobExecutionId, stepExecutionId);
    }

    public Map<String, Object> getJobExecutionSummary(Long executionId) {
        JobExecution jobExecution = getJobExecution(executionId);
        if (jobExecution == null) {
            return null;
        }

        return Map.of(
                "executionId", jobExecution.getId(),
                "jobName", jobExecution.getJobInstance().getJobName(),
                "status", jobExecution.getStatus(),
                "startTime", jobExecution.getStartTime(),
                "endTime", jobExecution.getEndTime(),
                "exitCode", jobExecution.getExitStatus().getExitCode(),
                "exitDescription", jobExecution.getExitStatus().getExitDescription(),
                "stepExecutions", jobExecution.getStepExecutions().stream()
                        .map(this::getStepExecutionSummary)
                        .collect(Collectors.toList())
        );
    }

    private Map<String, Object> getStepExecutionSummary(StepExecution stepExecution) {
        return Map.of(
                "stepName", stepExecution.getStepName(),
                "status", stepExecution.getStatus(),
                "readCount", stepExecution.getReadCount(),
                "writeCount", stepExecution.getWriteCount(),
                "skipCount", stepExecution.getSkipCount(),
                "commitCount", stepExecution.getCommitCount(),
                "rollbackCount", stepExecution.getRollbackCount(),
                "startTime", stepExecution.getStartTime(),
                "endTime", stepExecution.getEndTime()
        );
    }

    private Job getJobByName(String jobName) {
        if ("importUserJob".equals(jobName)) {
            return importUserJob;
        }
        throw new IllegalArgumentException("Unknown job: " + jobName);
    }

    public boolean stopJob(Long executionId) {
        try {
            JobExecution jobExecution = getJobExecution(executionId);
            if (jobExecution != null && jobExecution.getStatus().isRunning()) {
                jobExecution.setStatus(BatchStatus.STOPPING);
                jobRepository.update(jobExecution);
                return true;
            }
        } catch (Exception e) {
            // Log error
        }
        return false;
    }

    public List<JobExecution> getRecentJobExecutions(int count) {
        return getJobExecutions("importUserJob").stream()
                .limit(count)
                .collect(Collectors.toList());
    }

    public Map<String, Long> getJobStatistics() {
        List<JobExecution> allJobs = getJobExecutions("importUserJob");
        
        long activeJobs = allJobs.stream()
                .filter(job -> job.getStatus().isRunning())
                .count();
        
        long completedJobs = allJobs.stream()
                .filter(job -> job.getStatus() == BatchStatus.COMPLETED)
                .count();
        
        long failedJobs = allJobs.stream()
                .filter(job -> job.getStatus() == BatchStatus.FAILED)
                .count();
        
        return Map.of(
                "activeJobs", activeJobs,
                "completedJobs", completedJobs,
                "failedJobs", failedJobs
        );
    }
}
