package com.project.async;

import com.project.model.StudentRiskReport;
import com.project.service.DeltaAnalysisService;
import com.project.service.FakeJPlagService;
import com.project.stub.JobStore;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class AsyncJobService {

    private final FakeJPlagService fakeJPlagService;
    private final DeltaAnalysisService deltaAnalysisService;
    private final JobStore jobStore;

    @Async("analysisExecutor")
    public CompletableFuture<List<StudentRiskReport>> runAnalysis(String jobId) {
        try {
            jobStore.setStatus(jobId, "PROCESSING");
            var results = fakeJPlagService.getResults();
            var report = deltaAnalysisService.analyze(results);
            jobStore.setStatus(jobId, "COMPLETED");
            return CompletableFuture.completedFuture(report);
        } catch (Exception e) {
            jobStore.setStatus(jobId, "FAILED");
            throw e;
        }
    }
}
