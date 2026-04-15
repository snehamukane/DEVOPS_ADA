package com.project.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlagiarismResult {
    private String studentA;
    private String studentB;
    private double similarityScore;
}