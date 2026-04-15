package com.project.stub;

import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JobStore {
    private final ConcurrentHashMap<String, String> store = new ConcurrentHashMap<>();

    public void setStatus(String jobId, String status) {
        store.put(jobId, status);
    }

    public String getStatus(String jobId) {
        return store.getOrDefault(jobId, "NOT_FOUND");
    }

    public ConcurrentHashMap<String, String> getAllJobs() {
        return store;
    }
}
