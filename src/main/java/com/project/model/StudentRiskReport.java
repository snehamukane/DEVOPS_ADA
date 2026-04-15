package com.project.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentRiskReport {
    private String studentId;
    private double maxSimilarityScore;
    private RiskLevel riskLevel;
    private boolean isOutlier;
    private List<String> reasons;
}