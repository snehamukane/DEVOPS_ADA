package com.project.controller;

import com.project.async.AsyncJobService;
import com.project.model.StudentRiskReport;
import com.project.service.DeltaAnalysisService;
import com.project.service.FakeJPlagService;
import com.project.stub.JobStore;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final FakeJPlagService fakeJPlagService;
    private final DeltaAnalysisService deltaAnalysisService;
    private final AsyncJobService asyncJobService;
    private final JobStore jobStore;

    @GetMapping("/health")
    public String health() {
        return "Member 5 - Async Delta Analysis Module is running!";
    }

    @GetMapping("/report")
    public List<StudentRiskReport> getReport() {
        return deltaAnalysisService.analyze(fakeJPlagService.getResults());
    }

    @PostMapping("/start")
    public String startJob() {
        String jobId = UUID.randomUUID().toString();
        jobStore.setStatus(jobId, "PENDING");
        asyncJobService.runAnalysis(jobId);
        return "Job started. ID: " + jobId;
    }

    @GetMapping("/status/{jobId}")
    public String getStatus(@PathVariable String jobId) {
        return jobStore.getStatus(jobId);
    }

    @GetMapping("/jobs")
    public Object getAllJobs() {
        return jobStore.getAllJobs();
    }
}
