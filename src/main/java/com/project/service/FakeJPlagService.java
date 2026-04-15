
package com.project.service;

import com.project.model.PlagiarismResult;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FakeJPlagService {

    public List<PlagiarismResult> getResults() {
        return List.of(
                new PlagiarismResult("S001", "S002", 92.5),
                new PlagiarismResult("S001", "S003", 85.0),
                new PlagiarismResult("S002", "S004", 76.3),
                new PlagiarismResult("S003", "S005", 55.1),
                new PlagiarismResult("S004", "S006", 45.0),
                new PlagiarismResult("S005", "S007", 30.2),
                new PlagiarismResult("S006", "S008", 22.7),
                new PlagiarismResult("S007", "S008", 10.0));
    }
}