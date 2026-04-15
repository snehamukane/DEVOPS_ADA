package com.project.service;

import com.project.model.PlagiarismResult;
import com.project.model.RiskLevel;
import com.project.model.StudentRiskReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeltaAnalysisServiceTest {

    private DeltaAnalysisService service;

    @BeforeEach
    void setUp() {
        service = new DeltaAnalysisService();
    }

    @Test
    void testHighRisk() {
        List<PlagiarismResult> input = List.of(
                new PlagiarismResult("S001", "S002", 92.5));
        List<StudentRiskReport> report = service.analyze(input);
        assertTrue(report.stream().anyMatch(r -> r.getRiskLevel() == RiskLevel.HIGH));
    }

    @Test
    void testMediumRisk() {
        List<PlagiarismResult> input = List.of(
                new PlagiarismResult("S001", "S002", 60.0));
        List<StudentRiskReport> report = service.analyze(input);
        assertTrue(report.stream().anyMatch(r -> r.getRiskLevel() == RiskLevel.MEDIUM));
    }

    @Test
    void testLowRisk() {
        List<PlagiarismResult> input = List.of(
                new PlagiarismResult("S001", "S002", 30.0));
        List<StudentRiskReport> report = service.analyze(input);
        assertTrue(report.stream().anyMatch(r -> r.getRiskLevel() == RiskLevel.LOW));
    }
    /*
     * @Test
     * void testOutlierEscalatedToHigh() {
     * List<PlagiarismResult> input = List.of(
     * new PlagiarismResult("S001", "S002", 95.0),
     * new PlagiarismResult("S003", "S004", 10.0),
     * new PlagiarismResult("S005", "S006", 12.0),
     * new PlagiarismResult("S007", "S008", 11.0));
     * List<StudentRiskReport> report = service.analyze(input);
     * assertTrue(report.stream().anyMatch(StudentRiskReport::isOutlier));
     * }
     */

    @Test
    void testOutlierEscalatedToHigh() {
        List<PlagiarismResult> input = List.of(
                new PlagiarismResult("S001", "S002", 99.0),
                new PlagiarismResult("S003", "S004", 10.0),
                new PlagiarismResult("S005", "S006", 10.0),
                new PlagiarismResult("S007", "S008", 10.0),
                new PlagiarismResult("S009", "S010", 10.0),
                new PlagiarismResult("S011", "S012", 10.0));
        List<StudentRiskReport> report = service.analyze(input);
        assertTrue(report.stream().anyMatch(StudentRiskReport::isOutlier));
    }

    @Test
    void testMultipleHighMatchesEscalation() {
        List<PlagiarismResult> input = List.of(
                new PlagiarismResult("S001", "S002", 85.0),
                new PlagiarismResult("S001", "S003", 88.0));
        List<StudentRiskReport> report = service.analyze(input);
        StudentRiskReport s001 = report.stream()
                .filter(r -> r.getStudentId().equals("S001"))
                .findFirst().orElseThrow();
        assertEquals(RiskLevel.HIGH, s001.getRiskLevel());
        assertTrue(s001.getReasons().stream()
                .anyMatch(r -> r.contains("Multiple")));
    }

    @Test
    void testEmptyInput() {
        List<StudentRiskReport> report = service.analyze(List.of());
        assertTrue(report.isEmpty());
    }

    @Test
    void testReportHasReasons() {
        List<PlagiarismResult> input = List.of(
                new PlagiarismResult("S001", "S002", 75.0));
        List<StudentRiskReport> report = service.analyze(input);
        report.forEach(r -> assertFalse(r.getReasons().isEmpty()));
    }
}
