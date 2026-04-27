
package com.project.async;

import com.project.model.StudentRiskReport;
import com.project.service.DeltaAnalysisService;
import com.project.service.FakeJPlagService;
import com.project.stub.JobStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class AsyncJobServiceTest {

    private AsyncJobService asyncJobService;
    private JobStore jobStore;

    @BeforeEach
    void setUp() {
        jobStore = new JobStore();
        asyncJobService = new AsyncJobService(
                new FakeJPlagService(),
                new DeltaAnalysisService(),
                jobStore);
    }

    @Test
    void testJobCompletesSuccessfully() throws Exception {
        String jobId = "test-job-001";
        jobStore.setStatus(jobId, "PENDING");
        CompletableFuture<List<StudentRiskReport>> future = asyncJobService.runAnalysis(jobId);
        List<StudentRiskReport> result = future.get();
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void testJobStatusSetToCompleted() throws Exception {
        String jobId = "test-job-002";
        jobStore.setStatus(jobId, "PENDING");
        asyncJobService.runAnalysis(jobId).get();
        assertEquals("COMPLETED", jobStore.getStatus(jobId));
    }

    @Test
    void testJobStoreInitialStatus() {
        String jobId = "test-job-003";
        jobStore.setStatus(jobId, "PENDING");
        assertEquals("PENDING", jobStore.getStatus(jobId));
    }

    @Test
    void testJobStoreUnknownJob() {
        assertEquals("NOT_FOUND", jobStore.getStatus("nonexistent-job"));
    }

    @Test
    void testMultipleJobsTracked() {
        jobStore.setStatus("job-A", "PENDING");
        jobStore.setStatus("job-B", "COMPLETED");
        assertEquals("PENDING", jobStore.getStatus("job-A"));
        assertEquals("COMPLETED", jobStore.getStatus("job-B"));
        assertEquals(2, jobStore.getAllJobs().size());
    }

    @Test
    void testReportContainsRiskLevels() throws Exception {
        String jobId = "test-job-004";
        jobStore.setStatus(jobId, "PENDING");
        List<StudentRiskReport> result = asyncJobService.runAnalysis(jobId).get();
        result.forEach(r -> assertNotNull(r.getRiskLevel()));
    }

    @Test
    void testReportHasStudentIds() throws Exception {
        String jobId = "test-job-005";
        jobStore.setStatus(jobId, "PENDING");
        List<StudentRiskReport> result = asyncJobService.runAnalysis(jobId).get();
        result.forEach(r -> assertNotNull(r.getStudentId()));
    }
}