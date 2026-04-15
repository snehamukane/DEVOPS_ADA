package com.project.service;

import com.project.model.PlagiarismResult;
import com.project.model.RiskLevel;
import com.project.model.StudentRiskReport;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DeltaAnalysisService {

    private static final double HIGH_THRESHOLD = 80.0;
    private static final double MEDIUM_THRESHOLD = 50.0;

    public List<StudentRiskReport> analyze(List<PlagiarismResult> results) {
        // Build per-student max scores and match counts
        Map<String, Double> maxScores = new HashMap<>();
        Map<String, Integer> highMatchCount = new HashMap<>();

        for (PlagiarismResult r : results) {
            for (String student : List.of(r.getStudentA(), r.getStudentB())) {
                maxScores.merge(student, r.getSimilarityScore(), Math::max);
                if (r.getSimilarityScore() >= HIGH_THRESHOLD) {
                    highMatchCount.merge(student, 1, Integer::sum);
                }
            }
        }

        // Compute mean and std deviation for outlier detection
        Collection<Double> scores = maxScores.values();
        double mean = scores.stream().mapToDouble(d -> d).average().orElse(0);
        double stdDev = Math.sqrt(
                scores.stream().mapToDouble(d -> Math.pow(d - mean, 2)).average().orElse(0));

        // Build reports
        List<StudentRiskReport> reports = new ArrayList<>();
        for (Map.Entry<String, Double> entry : maxScores.entrySet()) {
            String student = entry.getKey();
            double score = entry.getValue();
            List<String> reasons = new ArrayList<>();

            // Base risk level
            RiskLevel risk;
            if (score >= HIGH_THRESHOLD) {
                risk = RiskLevel.HIGH;
                reasons.add("Similarity score " + score + "% exceeds HIGH threshold");
            } else if (score >= MEDIUM_THRESHOLD) {
                risk = RiskLevel.MEDIUM;
                reasons.add("Similarity score " + score + "% exceeds MEDIUM threshold");
            } else {
                risk = RiskLevel.LOW;
                reasons.add("Similarity score " + score + "% is within LOW range");
            }

            // Multiple high matches escalation
            int highMatches = highMatchCount.getOrDefault(student, 0);
            if (highMatches >= 2) {
                risk = RiskLevel.HIGH;
                reasons.add("Multiple high-similarity matches: " + highMatches);
            }

            // Outlier detection
            boolean isOutlier = score > mean + 2 * stdDev;
            if (isOutlier) {
                risk = RiskLevel.HIGH;
                reasons.add("Statistical outlier: score is 2+ std deviations above group mean");
            }

            reports.add(new StudentRiskReport(student, score, risk, isOutlier, reasons));
        }

        return reports;
    }
}