package com.example.workflow.dto;

import java.util.ArrayList;
import java.util.List;

public class ExecutionResponse {
    private boolean success;
    private String output;
    private List<String> logs = new ArrayList<>();
    private String error;
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }
    
    public List<String> getLogs() { return logs; }
    public void setLogs(List<String> logs) { this.logs = logs; }
    
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
